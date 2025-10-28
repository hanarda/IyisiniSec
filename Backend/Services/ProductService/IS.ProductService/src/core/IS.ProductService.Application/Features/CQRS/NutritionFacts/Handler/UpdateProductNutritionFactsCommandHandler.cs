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
    public class UpdateProductNutritionFactsCommandHandler : IRequestHandler<UpdateProductNutritionFactsCommand>
    {
        private readonly IMongoUnitOfWork _mongoUnitOfWork;
        private readonly IReadRepositoryNoSQL<ProductNutritionFactsHistory> _readHistoryRepository;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFacts> _writeRepositoryNoSQL;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFactsHistory> _writeHistoryRepository;
        private readonly IMapper _mapper;

        public UpdateProductNutritionFactsCommandHandler(IMongoUnitOfWork mongoUnitOfWork,
            IReadRepositoryNoSQL<ProductNutritionFactsHistory> readRepositoryNoSQL,
            IWriteRepositoryNoSQL<ProductNutritionFacts> writeRepositoryNoSQL, IMapper mapper, 
            IWriteRepositoryNoSQL<ProductNutritionFactsHistory> writeHistoryRepository)
        {
            _mongoUnitOfWork = mongoUnitOfWork;
            _readHistoryRepository = readRepositoryNoSQL;
            _writeRepositoryNoSQL = writeRepositoryNoSQL;
            _mapper = mapper;
            _writeHistoryRepository = writeHistoryRepository;
        }

        public async Task Handle(UpdateProductNutritionFactsCommand request, CancellationToken cancellationToken)
        {
            await _mongoUnitOfWork.BeginTransactionAsync();

            try
            {


                var newNutritionFacts = _mapper.Map<ProductNutritionFacts>(request);
                await _writeRepositoryNoSQL.UpdateAsync(request.Id, newNutritionFacts);

                var oldNutritionFacts = await _readHistoryRepository.GetAsync(x => x.ProductId == newNutritionFacts.ProductId);
                if (oldNutritionFacts != null)
                {
                    oldNutritionFacts.IsCurrent = false;
                    await _writeHistoryRepository.UpdateAsync(oldNutritionFacts.Id, oldNutritionFacts);

                    var nutritionFactsHistory = new ProductNutritionFactsHistory
                    {
                        ProductId = newNutritionFacts.ProductId,
                        Calories = newNutritionFacts.Calories,
                        SaturatedFat = newNutritionFacts.SaturatedFat,
                        Carbohydrate = newNutritionFacts.Carbohydrate,
                        CreatedAt = DateTime.UtcNow,
                        Fat = newNutritionFacts.Fat,
                        Fibre = newNutritionFacts.Fibre,
                        IsCurrent = true,
                        PerPortion = newNutritionFacts.PerPortion,
                        Protein = newNutritionFacts.Protein,
                        ServingSize = newNutritionFacts.ServingSize,
                        Sugars = newNutritionFacts.Sugars,
                        TransFat = newNutritionFacts.TransFat,
                        Version = oldNutritionFacts.Version + 1,
                        ExtraFields = newNutritionFacts.ExtraFields
                    };

                    await _writeHistoryRepository.AddAsync(nutritionFactsHistory);
                }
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
