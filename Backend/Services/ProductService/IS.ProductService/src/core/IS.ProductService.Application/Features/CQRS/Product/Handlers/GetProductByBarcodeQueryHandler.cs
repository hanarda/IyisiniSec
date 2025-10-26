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
    public class GetProductByBarcodeQueryHandler : IRequestHandler<GetProductByBarcodeQuery, GetProductByBarcodeQueryResult>
    {
        private readonly IReadRepositorySQL<Domain.Entities.Product> _readRepositorySQL;
        private readonly IMapper _mapper;

        public GetProductByBarcodeQueryHandler(IReadRepositorySQL<Domain.Entities.Product> readRepositorySQL, IMapper mapper)
        {
            _readRepositorySQL = readRepositorySQL;
            _mapper = mapper;
        }

        public async Task<GetProductByBarcodeQueryResult> Handle(GetProductByBarcodeQuery request, CancellationToken cancellationToken)
        {
            var queryable = _readRepositorySQL.Table
                .AsNoTracking()
                .AsQueryable(); 

            // BURAYE EKLEMELER OLACAK.

            var product = await queryable.Where(p => p.Barcode == request.Barcode).FirstOrDefaultAsync();

            return _mapper.Map<GetProductByBarcodeQueryResult>(product);
            
        }
    }
}
