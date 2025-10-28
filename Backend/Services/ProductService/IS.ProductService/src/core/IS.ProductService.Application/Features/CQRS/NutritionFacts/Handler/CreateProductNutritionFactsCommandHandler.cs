using AutoMapper;
using IS.ProductService.Application.Features.CQRS.NutritionFacts.Command;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Domain.Snapshots;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.NutritionFacts.Handler
{
    public class CreateProductNutritionFactsCommandHandler : IRequestHandler<CreateProductNutritionFactsCommand>
    {
        private readonly IWriteRepositoryNoSQL<ProductNutritionFacts> _nutritionWriteRepo;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFactsHistory> _nutritionHistoryWriteRepo;
        private readonly IMongoUnitOfWork _mongoUnitOfWork;
        private readonly IMapper _mapper;

        public CreateProductNutritionFactsCommandHandler(IWriteRepositoryNoSQL<ProductNutritionFacts> nutritionWriteRepo,
            IWriteRepositoryNoSQL<ProductNutritionFactsHistory> nutritionHistoryWriteRepo,
            IMongoUnitOfWork mongoUnitOfWork, IMapper mapper)
        {
            _nutritionWriteRepo = nutritionWriteRepo;
            _nutritionHistoryWriteRepo = nutritionHistoryWriteRepo;
            _mongoUnitOfWork = mongoUnitOfWork;
            _mapper = mapper;
        }

        public async Task Handle(CreateProductNutritionFactsCommand request, CancellationToken cancellationToken)
        {
            await _mongoUnitOfWork.BeginTransactionAsync();

            try
            {
                var nutritionFacts = _mapper.Map<ProductNutritionFacts>(request);
                await _nutritionWriteRepo.AddAsync(nutritionFacts);

                var nutritionFactsHistory = new ProductNutritionFactsHistory
                {
                    ProductId = nutritionFacts.ProductId,
                    Calories = nutritionFacts.Calories,
                    SaturatedFat = nutritionFacts.SaturatedFat,
                    Carbohydrate = nutritionFacts.Carbohydrate,
                    CreatedAt = DateTime.UtcNow,
                    Fat = nutritionFacts.Fat,
                    Fibre = nutritionFacts.Fibre,
                    IsCurrent = true,
                    PerPortion = nutritionFacts.PerPortion,
                    Protein = nutritionFacts.Protein,
                    ServingSize = nutritionFacts.ServingSize,
                    Sugars = nutritionFacts.Sugars,
                    TransFat = nutritionFacts.TransFat,
                    Version = 1,
                    ExtraFields = nutritionFacts.ExtraFields
                };

                await _nutritionHistoryWriteRepo.AddAsync(nutritionFactsHistory);

                await _mongoUnitOfWork.CommitTransactionAsync();
            }
            catch (Exception)
            {
                await _mongoUnitOfWork.AbortTransactionAsync();
                throw;
            }
        }
    }
}
