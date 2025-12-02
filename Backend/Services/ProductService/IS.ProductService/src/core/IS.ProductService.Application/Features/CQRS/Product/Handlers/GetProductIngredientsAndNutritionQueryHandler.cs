using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class GetProductIngredientsAndNutritionQueryHandler : IRequestHandler<GetProductIngredientsAndNutritionQuery, GetProductIngredientsAndNutritionQueryResult>
    {
        private readonly IReadRepositoryNoSQL<ProductIngredients> _ingredientsRepo;
        private readonly IReadRepositoryNoSQL<ProductNutritionFacts> _nutritionRepo;

        public GetProductIngredientsAndNutritionQueryHandler(
            IReadRepositoryNoSQL<ProductIngredients> ingredientsRepo,
            IReadRepositoryNoSQL<ProductNutritionFacts> nutritionRepo)
        {
            _ingredientsRepo = ingredientsRepo;
            _nutritionRepo = nutritionRepo;
        }

        public async Task<GetProductIngredientsAndNutritionQueryResult> Handle(GetProductIngredientsAndNutritionQuery request, CancellationToken cancellationToken)
        {
            var ingredientsDoc = await _ingredientsRepo.GetAsync(x => x.ProductId == request.ProductId);
            var nutritionDoc = await _nutritionRepo.GetAsync(x => x.ProductId == request.ProductId);

            return new GetProductIngredientsAndNutritionQueryResult
            {
                ProductId = request.ProductId,
                Ingredients = MapIngredients(ingredientsDoc?.Ingredients),
                NutritionFacts = MapNutritionFacts(nutritionDoc)
            };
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
