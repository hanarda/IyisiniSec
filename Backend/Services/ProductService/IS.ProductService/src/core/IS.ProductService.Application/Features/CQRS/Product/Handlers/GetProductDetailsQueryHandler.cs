using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class GetProductDetailsQueryHandler : IRequestHandler<GetProductDetailsQuery, GetProductDetailsQueryResult>
    {
        private readonly IReadRepositorySQL<Domain.Entities.Product> _productRepo;
        private readonly IReadRepositoryNoSQL<ProductIngredients> _ingredientsRepo;
        private readonly IReadRepositoryNoSQL<ProductNutritionFacts> _nutritionRepo;

        public GetProductDetailsQueryHandler(
            IReadRepositorySQL<Domain.Entities.Product> productRepo,
            IReadRepositoryNoSQL<ProductIngredients> ingredientsRepo,
            IReadRepositoryNoSQL<ProductNutritionFacts> nutritionRepo)
        {
            _productRepo = productRepo;
            _ingredientsRepo = ingredientsRepo;
            _nutritionRepo = nutritionRepo;
        }

        public async Task<GetProductDetailsQueryResult> Handle(GetProductDetailsQuery request, CancellationToken cancellationToken)
        {
            var product = await _productRepo.Table
              .Include(p => p.Category)
              .Include(p => p.Brand)
              .Include(p => p.ProductImages)
              .Include(p => p.ProductVariants)
              .AsNoTracking()
              .AsSplitQuery()
              .FirstOrDefaultAsync(p => p.Id == request.Id, cancellationToken);

            if (product == null) return null;

            // MongoDB veya ba�ka bir asenkron kaynaktan veri �ekiyorsan�z bunlar� Task.WhenAll ile paralel alabilirsiniz (Performans i�in)
            var ingredientsTask = _ingredientsRepo.GetAsync(x => x.ProductId == product.Id);
            var nutritionTask = _nutritionRepo.GetAsync(x => x.ProductId == product.Id);

            await Task.WhenAll(ingredientsTask, nutritionTask);

            var ingredientsDoc = await ingredientsTask;
            var nutritionDoc = await nutritionTask;

            var result = new GetProductDetailsQueryResult
            {
                Id = product.Id,
                ProductName = product.ProductName,
                BrandName = product.Brand?.BrandName ?? "",
                CategoryName = product.Category?.CategoryName ?? "",
                CategoryId = product.Category?.Id ?? "",
                IsFinal = product.IsFinal,
                ImageUrls = product.ProductImages?.OrderBy(i => i.Order).Select(i => i.ImageUrl).ToList() ?? new List<string>(),
                Ingredients = MapIngredients(ingredientsDoc?.Ingredients),
                NutritionFacts = MapNutritionFacts(nutritionDoc)
            };

            return result;
        }

        private List<IngredientDto> MapIngredients(List<Ingredient> ingredients)
        {
            if (ingredients == null) return new List<IngredientDto>();

            return ingredients.Select(i => new IngredientDto
            {
                Name = i.Name,
                Percentage = i.Percentage,
                ECode = i.ECode,
                SubIngredients = MapSubIngredients(i.SubIngredients)
            }).ToList();
        }

        private List<SubIngredientDto> MapSubIngredients(List<Ingredient> subIngredients)
        {
            if (subIngredients == null) return new List<SubIngredientDto>();

            return subIngredients.Select(s => new SubIngredientDto
            {
                Name = s.Name,
                Percentage = s.Percentage,
                ECode = s.ECode
            }).ToList();
        }

        private ProductNutritionFactsDto MapNutritionFacts(ProductNutritionFacts nutrition)
        {
            if (nutrition == null) return null;

            return new ProductNutritionFactsDto
            {
                ServingSize = nutrition.ServingSize,
                PerPortion = nutrition.PerPortion,
                Calories = nutrition.Calories,
                Fat = nutrition.Fat,
                SaturatedFat = nutrition.SaturatedFat,
                TransFat = nutrition.TransFat,
                Carbohydrate = nutrition.Carbohydrate,
                Fibre = nutrition.Fibre,
                Sugars = nutrition.Sugars,
                Protein = nutrition.Protein,
                ExtraFields = nutrition.ExtraFields
            };
        }
    }
}
