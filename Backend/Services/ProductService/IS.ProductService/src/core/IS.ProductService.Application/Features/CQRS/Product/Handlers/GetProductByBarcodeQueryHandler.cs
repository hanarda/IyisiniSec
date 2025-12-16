using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class GetProductByBarcodeQueryHandler : IRequestHandler<GetProductByBarcodeQuery, string?>
    {
        private readonly IReadRepositorySQL<Domain.Entities.ProductVariants> _variantReadRepositorySQL;
        private readonly IReadRepositorySQL<Domain.Entities.Product> _productReadRepository;
        private readonly IMapper _mapper;

        public GetProductByBarcodeQueryHandler(IReadRepositorySQL<Domain.Entities.ProductVariants> readRepositorySQL, IMapper mapper, IReadRepositorySQL<Domain.Entities.Product> productReadRepository)
        {
            _variantReadRepositorySQL = readRepositorySQL;
            _mapper = mapper;
            _productReadRepository = productReadRepository;
        }

        public async Task<string?> Handle(GetProductByBarcodeQuery request, CancellationToken cancellationToken)
        {
            var variant = await _variantReadRepositorySQL.Table
                .AsNoTracking()
                .Where(v => v.Barcode == request.Barcode)
                .FirstOrDefaultAsync(cancellationToken);

            if (variant == null)
                return null; 

            var productId = variant.ProductId;

            return productId;

        }
    }
}
