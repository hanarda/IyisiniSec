using IS.ProductService.Application.Features.CQRS.Brand.Commands;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Brand.Handlers
{
    public class CreateBrandCommandHandler : IRequestHandler<CreateBrandCommand>
    {
        private readonly IUnitOfWork _unitOfWork;

        public CreateBrandCommandHandler(IUnitOfWork unitOfWork)
        {
            _unitOfWork = unitOfWork;
        }

        public async Task Handle(CreateBrandCommand request, CancellationToken cancellationToken)
        {
            var newBrand = new IS.ProductService.Domain.Entities.Brand
            {
                BrandName = request.BrandName,

            };

            await _unitOfWork.Brands.AddAsync(newBrand);
            await _unitOfWork.SaveChangesAsync(cancellationToken);
        }
    }
}
