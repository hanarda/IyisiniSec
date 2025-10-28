using IS.ProductService.Application.Features.CQRS.Brand.Commands;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Brand.Handlers
{
    public class DeleteBrandCommandHandler : IRequestHandler<DeleteBrandCommand>
    {
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Brand> _readRepository;
        private readonly IUnitOfWork _unitOfWork;

        public DeleteBrandCommandHandler(IReadRepositorySQL<IS.ProductService.Domain.Entities.Brand> readRepository, 
            IUnitOfWork unitOfWork)
        {
            _readRepository = readRepository;
            _unitOfWork = unitOfWork;
        }

        public async Task Handle(DeleteBrandCommand request, CancellationToken cancellationToken)
        {
            var brandToDelete = await _readRepository.GetByIdAsync(request.BrandId);

            if (brandToDelete == null)
            {
                throw new Exception($"Brand with ID {request.BrandId} not found.");
            }

             _unitOfWork.Brands.Delete(brandToDelete);
            await _unitOfWork.SaveChangesAsync(cancellationToken);
        }
    }
}
