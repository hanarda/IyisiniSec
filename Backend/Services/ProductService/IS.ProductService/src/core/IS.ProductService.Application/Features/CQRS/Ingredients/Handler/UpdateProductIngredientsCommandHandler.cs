using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Ingredients.Command;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Domain.Entities;
using IS.ProductService.Domain.Snapshots;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Ingredients.Handler
{
    public class UpdateProductIngredientsCommandHandler : IRequestHandler<UpdateProductIngredientsCommand>
    {
        private readonly IWriteRepositoryNoSQL<ProductIngredients> _ingredientRepository;
        private readonly IWriteRepositoryNoSQL<ProductIngredientsHistory> _historyWriteRepository;
        private readonly IReadRepositoryNoSQL<ProductIngredientsHistory> _historyReadRepository;
        private readonly IMongoUnitOfWork _mongoUow;
        private readonly IMapper _mapper;

        public UpdateProductIngredientsCommandHandler(IWriteRepositoryNoSQL<ProductIngredients> ingredientRepository, 
            IWriteRepositoryNoSQL<ProductIngredientsHistory> historyWriteRepository, 
            IReadRepositoryNoSQL<ProductIngredientsHistory> historyReadRepository, IMongoUnitOfWork mongoUow, IMapper mapper)
        {
            _ingredientRepository = ingredientRepository;
            _historyWriteRepository = historyWriteRepository;
            _historyReadRepository = historyReadRepository;
            _mongoUow = mongoUow;
            _mapper = mapper;
        }

        public async Task Handle(UpdateProductIngredientsCommand request, CancellationToken cancellationToken)
        {
            await _mongoUow.BeginTransactionAsync(cancellationToken);
            try
            {
                var newIngredients = _mapper.Map<ProductIngredients>(request);

                await _ingredientRepository.UpdateAsync(newIngredients.Id, newIngredients, _mongoUow.Session);

                var oldHistory = await _historyReadRepository.GetAsync(x => x.ProductId == newIngredients.ProductId);
                if (oldHistory != null)
                {
                    oldHistory.IsCurrent = false;
                    await _historyWriteRepository.UpdateAsync(oldHistory.Id, oldHistory, _mongoUow.Session);


                    var history = new ProductIngredientsHistory
                    {
                        ProductId = newIngredients.ProductId,
                        Ingredients = newIngredients.Ingredients,
                        IsCurrent = true,
                        Version = oldHistory.Version + 1,
                    };

                    await _historyWriteRepository.AddAsync(history, _mongoUow.Session);
                }
            } catch (Exception)
            {
               await _mongoUow.AbortTransactionAsync(cancellationToken);
            }

        }
    }
}
