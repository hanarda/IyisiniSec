using IS.ProductService.Application.Features.CQRS.Product.Commands;
using IS.ProductService.Application.IRepositories.NoSQL;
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
    public class DeleteProductCommandHandler : IRequestHandler<DeleteProductCommand>
    {
        private readonly IReadRepositorySQL<Domain.Entities.Product> _productReadRepo;
        private readonly IUnitOfWork _unitOfWork;
        private readonly IWriteRepositoryNoSQL<ProductIngredients> _ingredientsWriteRepo;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFacts> _nutritionWriteRepo;
        private readonly IWriteRepositoryNoSQL<ProductIngredientsHistory> _ingredientsHistoryWriteRepo;
        private readonly IWriteRepositoryNoSQL<ProductNutritionFactsHistory> _nutritionHistoryWriteRepo;
        private readonly IMongoUnitOfWork _mongoUnitOfWork;
        private readonly ILogger<DeleteProductCommandHandler> _logger;

        public DeleteProductCommandHandler(
            IReadRepositorySQL<Domain.Entities.Product> productReadRepo,
            IUnitOfWork unitOfWork,
            IWriteRepositoryNoSQL<ProductIngredients> ingredientsWriteRepo,
            IWriteRepositoryNoSQL<ProductNutritionFacts> nutritionWriteRepo,
            IWriteRepositoryNoSQL<ProductIngredientsHistory> ingredientsHistoryWriteRepo,
            IWriteRepositoryNoSQL<ProductNutritionFactsHistory> nutritionHistoryWriteRepo,
            IMongoUnitOfWork mongoUnitOfWork,
            ILogger<DeleteProductCommandHandler> logger)
        {
            _productReadRepo = productReadRepo;
            _unitOfWork = unitOfWork;
            _ingredientsWriteRepo = ingredientsWriteRepo;
            _nutritionWriteRepo = nutritionWriteRepo;
            _ingredientsHistoryWriteRepo = ingredientsHistoryWriteRepo;
            _nutritionHistoryWriteRepo = nutritionHistoryWriteRepo;
            _mongoUnitOfWork = mongoUnitOfWork;
            _logger = logger;
        }

        public async Task Handle(DeleteProductCommand request, CancellationToken cancellationToken)
        {
            var product = await _productReadRepo.GetByIdAsync(request.ProductId);
            if (product == null)
            {
                throw new Exception("Product not found");
            }

            try
            {
                await _mongoUnitOfWork.BeginTransactionAsync();

                await _ingredientsWriteRepo.DeleteRangeAsync(x => x.ProductId == request.ProductId, _mongoUnitOfWork.Session);
                await _nutritionWriteRepo.DeleteRangeAsync(x => x.ProductId == request.ProductId, _mongoUnitOfWork.Session);
                await _ingredientsHistoryWriteRepo.DeleteRangeAsync(x => x.ProductId == request.ProductId, _mongoUnitOfWork.Session);
                await _nutritionHistoryWriteRepo.DeleteRangeAsync(x => x.ProductId == request.ProductId, _mongoUnitOfWork.Session);

                await _mongoUnitOfWork.CommitTransactionAsync(cancellationToken);

                _unitOfWork.Products.Delete(product);
                await _unitOfWork.SaveChangesAsync(cancellationToken);
            }
            catch (Exception ex)
            {
                await _mongoUnitOfWork.AbortTransactionAsync(cancellationToken);
                _logger.LogError(ex, "Error occurred while deleting product {ProductId}", request.ProductId);
                throw;
            }
        }
    }
}
