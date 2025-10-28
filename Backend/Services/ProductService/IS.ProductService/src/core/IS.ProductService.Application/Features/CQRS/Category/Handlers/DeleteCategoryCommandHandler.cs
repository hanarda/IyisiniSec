using IS.ProductService.Application.Features.CQRS.Category.Commands;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Handlers
{
    public class DeleteCategoryCommandHandler : IRequestHandler<DeleteCategoryCommand>
    {
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Category> _readRepositorySQL;
        private readonly IUnitOfWork _unitOfWork;

        public DeleteCategoryCommandHandler(IReadRepositorySQL<Domain.Entities.Category> readRepositorySQL, 
            IUnitOfWork unitOfWork)
        {
            _readRepositorySQL = readRepositorySQL;
            _unitOfWork = unitOfWork;
        }

        public async Task Handle(DeleteCategoryCommand request, CancellationToken cancellationToken)
        {
            var categoryToDelete = await _readRepositorySQL.GetByIdAsync(request.Id);

            if (categoryToDelete != null)
            {
                _unitOfWork.Categories.Delete(categoryToDelete);
                await _unitOfWork.SaveChangesAsync();
            }
        }
    }
}
