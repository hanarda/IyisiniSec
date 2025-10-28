using AutoMapper;
using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Domain.Entities;
using IS.ProductService.Domain.Snapshots;
using MediatR;
using Microsoft.Extensions.Logging;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Infrastructure.Jobs
{
    public class MongoDataProcessor : IMongoDataProcessor
    {
        private readonly IMongoUnitOfWork _mongoUnitOfWork;
        private readonly IWriteRepositoryNoSQL<ProductIngredients> _writeIngredientsRepo;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFacts> _writeNutritionFactsRepo;
        private readonly IWriteRepositoryNoSQL<ProductIngredientsHistory> _writeIngredientsHistoryRepo;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFactsHistory> _writeNutritionFactsHistoryRepo;
        private readonly IMapper _mapper;
        private readonly ILogger<MongoDataProcessor> _logger;
        public MongoDataProcessor(IMongoUnitOfWork mongoUnitOfWork, IWriteRepositoryNoSQL<ProductIngredients> writeIngredientsRepo,
                IWriteRepositoryNoSQL<ProductNutritionFacts> writeNutritionFactsRepo, IWriteRepositoryNoSQL<ProductIngredientsHistory> writeIngredientsHistoryRepo,
                IWriteRepositoryNoSQL<ProductNutritionFactsHistory> writeNutritionFactsHistoryRepo, IMapper mapper, ILogger<MongoDataProcessor> logger)
        {
            _mongoUnitOfWork = mongoUnitOfWork;
            _writeIngredientsRepo = writeIngredientsRepo;
            _writeNutritionFactsRepo = writeNutritionFactsRepo;
            _writeIngredientsHistoryRepo = writeIngredientsHistoryRepo;
            _writeNutritionFactsHistoryRepo = writeNutritionFactsHistoryRepo;
            _mapper = mapper;
            _logger = logger;
        }

        public async Task ProcessMongoData(string productId, CreateProductIngredientsDto ingredientsDto, CreateProductNutritionFactsDto nutritionFactsDto)
        {
            try
            {
                await _mongoUnitOfWork.BeginTransactionAsync();

                var ingredientsDoc = _mapper.Map<ProductIngredients>(ingredientsDto.Ingredients);
                ingredientsDoc.ProductId = productId;
                await _writeIngredientsRepo.AddAsync(ingredientsDoc);

                var nutritionDoc = _mapper.Map<ProductNutritionFacts>(nutritionFactsDto);
                nutritionDoc.ProductId = productId;
                await _writeNutritionFactsRepo.AddAsync(nutritionDoc);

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

                await _writeIngredientsHistoryRepo.AddAsync(ingredientsHistoryDoc);
                await _writeNutritionFactsHistoryRepo.AddAsync(nutritionHistoryDoc);

                await _mongoUnitOfWork.CommitTransactionAsync();
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "MongoDataProcessor başarısız oldu. ProductId: {ProductId}. Tekrar denenecek.", productId);
                throw; 
            }
        }
    }
}
