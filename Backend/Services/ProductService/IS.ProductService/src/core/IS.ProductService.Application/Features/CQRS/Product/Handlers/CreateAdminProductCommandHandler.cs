using AutoMapper;
using Hangfire;
using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.Features.CQRS.Product.Commands;
using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using IS.ProductService.Domain.Snapshots;
using MediatR;
using Microsoft.Extensions.Logging;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class CreateAdminProductCommandHandler : IRequestHandler<CreateAdminProductCommand>
    {
        private readonly IWriteRepositorySQL<Domain.Entities.Product> _writeProductRepo;
        private readonly IWriteRepositorySQL<ProductImage> _writeImageRepo;
        private readonly IWriteRepositoryNoSQL<ProductIngredients> _writeIngredientsRepo;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFacts> _writeNutritionFactsRepo;
        private readonly IWriteRepositoryNoSQL<ProductIngredientsHistory> _writeIngredientsHistoryRepo;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFactsHistory> _writeNutritionFactsHistoryRepo;
        private readonly IMapper _mapper;
        private readonly IMongoUnitOfWork _mongoUnitOfWork;
        private readonly IUnitOfWork _unitOfWork;
        //private readonly IBackgroundJobClient _backgroundJobClient;
        private readonly ILogger<CreateAdminProductCommandHandler> _logger;

        public CreateAdminProductCommandHandler(IWriteRepositorySQL<Domain.Entities.Product> writeProductRepo,
            IWriteRepositorySQL<ProductImage> writeImageRepo, IWriteRepositoryNoSQL<ProductIngredients> writeIngredientsRepo,
            IWriteRepositoryNoSQL<ProductNutritionFacts> writeNutritionFactsRepo, IWriteRepositoryNoSQL<ProductIngredientsHistory> writeIngredientsHistoryRepo,
                IWriteRepositoryNoSQL<ProductNutritionFactsHistory> writeNutritionFactsHistoryRepo, IMapper mapper,
                 IUnitOfWork unitOfWork, IMongoUnitOfWork mongoUnitOfWork, ILogger<CreateAdminProductCommandHandler> logger)
        {
            _writeProductRepo = writeProductRepo;
            _writeImageRepo = writeImageRepo;
            _writeIngredientsRepo = writeIngredientsRepo;
            _writeNutritionFactsRepo = writeNutritionFactsRepo;
            _writeIngredientsHistoryRepo = writeIngredientsHistoryRepo;
            _writeNutritionFactsHistoryRepo = writeNutritionFactsHistoryRepo;
            _mapper = mapper;
            //_backgroundJobClient = backgroundJobClient;
            _unitOfWork = unitOfWork;
            _mongoUnitOfWork = mongoUnitOfWork;
            _logger = logger;
        }

        public async Task Handle(CreateAdminProductCommand request, CancellationToken cancellationToken)
        {
            var newProduct = _mapper.Map<Domain.Entities.Product>(request);
            await _writeProductRepo.AddAsync(newProduct);

            var newProductId = newProduct.Id;

            if (request.ProductImages != null && request.ProductImages.Any())
            {
                var productImages = _mapper.Map<List<ProductImage>>(request.ProductImages);

                foreach (var img in productImages)
                {
                    img.ProductId = newProductId;
                }

                await _writeImageRepo.AddRangeAsync(productImages);
            }

            await _unitOfWork.SaveChangesAsync(cancellationToken);
            
            try
            {
                await _mongoUnitOfWork.BeginTransactionAsync();

                // Manual mapping for Ingredients to avoid AutoMapper recursion issues
                var ingredientsDoc = new ProductIngredients
                {
                    ProductId = newProductId,
                    Ingredients = MapIngredients(request.Ingredients.Ingredients),
                    LastUpdatedAt = DateTime.UtcNow
                };
                
                await _writeIngredientsRepo.AddAsync(ingredientsDoc, _mongoUnitOfWork.Session);

                var nutritionDoc = _mapper.Map<ProductNutritionFacts>(request.NutritionFacts);
                nutritionDoc.ProductId = newProductId;
                await _writeNutritionFactsRepo.AddAsync(nutritionDoc, _mongoUnitOfWork.Session);

                var ingredientsHistoryDoc = new ProductIngredientsHistory
                {
                    ProductId = ingredientsDoc.ProductId,
                    Ingredients = ingredientsDoc.Ingredients,
                    CreatedAt = DateTime.UtcNow,
                    Version = 1,
                    IsCurrent = true
                };

                var nutritionHistoryDoc = new ProductNutritionFactsHistory
                {
                    ProductId = nutritionDoc.ProductId,
                    ServingSize = nutritionDoc.ServingSize,
                    PerPortion = nutritionDoc.PerPortion,
                    Calories = nutritionDoc.Calories,
                    Fat = nutritionDoc.Fat,
                    SaturatedFat = nutritionDoc.SaturatedFat,
                    TransFat = nutritionDoc.TransFat,
                    Carbohydrate = nutritionDoc.Carbohydrate,
                    Fibre = nutritionDoc.Fibre,
                    Sugars = nutritionDoc.Sugars,
                    Protein = nutritionDoc.Protein,
                    ExtraFields = nutritionDoc.ExtraFields,
                    CreatedAt = DateTime.UtcNow,
                    Version = 1,
                    IsCurrent = true
                };

                await _writeIngredientsHistoryRepo.AddAsync(ingredientsHistoryDoc, _mongoUnitOfWork.Session);
                await _writeNutritionFactsHistoryRepo.AddAsync(nutritionHistoryDoc, _mongoUnitOfWork.Session);

                await _mongoUnitOfWork.CommitTransactionAsync(cancellationToken);
            }
            catch (Exception ex)
            {
                await _mongoUnitOfWork.AbortTransactionAsync(cancellationToken);

                // 3. Hata Yönetimi: SAGA (DEĞİŞİKLİK YOK)
                _logger.LogCritical(ex,
                    "KRİTİK HATA: Product (ID: {ProductId}) Postgre'ye yazıldı ancak Mongo transaction'ı BAŞARISIZ OLDU. İşlem arka plana alınıyor.",
                    newProductId);

                //_backgroundJobClient.Enqueue<IMongoDataProcessor>(
                //    processor => processor.ProcessMongoData(
                //        newProductId,
                //        request.Ingredients,
                //        request.NutritionFacts)
                //);
            }
        }


        private List<Ingredient> MapIngredients(List<IngredientDto> dtos)
        {
            if (dtos == null) return new List<Ingredient>();

            var result = new List<Ingredient>();
            foreach (var dto in dtos)
            {
                var ingredient = new Ingredient
                {
                    Name = dto.Name,
                    Percentage = dto.Percentage,
                    ECode = dto.ECode,
                    SubIngredients = MapSubIngredients(dto.SubIngredients) 
                };
                result.Add(ingredient);
            }
            return result;
        }

        private List<Ingredient> MapSubIngredients(List<SubIngredientDto> dtos)
        {
            if (dtos == null) return new List<Ingredient>();

            var result = new List<Ingredient>();
            foreach (var dto in dtos)
            {
                var ingredient = new Ingredient
                {
                    Name = dto.Name,
                    Percentage = dto.Percentage,
                    ECode = dto.ECode,
                    SubIngredients = new List<Ingredient>() // SubIngredientDto has no children based on current definition
                };
                result.Add(ingredient);
            }
            return result;
        }
    }
}
