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
    public class CreateProductIngredientsCommandHandler : IRequestHandler<CreateProductIngredientsCommand>
    {
        private readonly IWriteRepositoryNoSQL<ProductIngredients> _repository;
        private readonly IWriteRepositoryNoSQL<ProductIngredientsHistory> _historyWriteRepo;
        private readonly IMapper _mapper;
        private readonly IMongoUnitOfWork _mongoUoW;

        public CreateProductIngredientsCommandHandler(IWriteRepositoryNoSQL<ProductIngredients> repository,
            IWriteRepositoryNoSQL<ProductIngredientsHistory> historyWriteRepo,
             IMapper mapper, IMongoUnitOfWork mongoUoW)
        {
            _repository = repository;
            _historyWriteRepo = historyWriteRepo;
            _mapper = mapper;
            _mongoUoW = mongoUoW;
        }

        public async Task Handle(CreateProductIngredientsCommand request, CancellationToken cancellationToken)
        {
            await _mongoUoW.BeginTransactionAsync();

            try
            {
                var ingredients = _mapper.Map<ProductIngredients>(request);
                await _repository.AddAsync(ingredients, _mongoUoW.Session);

                var history = new ProductIngredientsHistory
                {
                    ProductId = ingredients.ProductId,
                    Ingredients = ingredients.Ingredients,
                    Version = 1,
                    IsCurrent = true,
                    CreatedAt = DateTime.UtcNow,
                };

                await _historyWriteRepo.AddAsync(history, _mongoUoW.Session);

                await _mongoUoW.CommitTransactionAsync(cancellationToken);
            }
            catch (Exception)
            {
                await _mongoUoW.AbortTransactionAsync(cancellationToken);
                throw;
            }

        }
    }
}
