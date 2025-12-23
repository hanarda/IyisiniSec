using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Application.IRepositories.SQL.Specifics;
using IS.ProductService.Domain.Entities;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class GetPendingProductsQueryHandler : IRequestHandler<GetPendingProductsQuery, List<GetAllProductsQueryResult>>
    {
        private readonly IReadRepositorySQL<Domain.Entities.Product> _readRepository;

        public GetPendingProductsQueryHandler(IReadRepositorySQL<Domain.Entities.Product> productRepository)
        {
            _readRepository = productRepository;
        }

        public async Task<List<GetAllProductsQueryResult>> Handle(GetPendingProductsQuery request, CancellationToken cancellationToken)
        {
            var queryable = _readRepository.Table
                .Include(p => p.ProductImages)
                .Include(p => p.ProductVariants)
                .AsNoTracking();

            var products = await queryable
                .Where(p => p.IsFinal == false)
                .OrderByDescending(p => p.CreatedAt)
                .Skip((request.CurrentPage - 1) * request.Size)
                .Take(request.Size)
                .ToListAsync(cancellationToken);

            return products.Select(p => new GetAllProductsQueryResult
            {
                Id = p.Id,
                ProductName = p.ProductName,
                Barcode = p.ProductVariants?.FirstOrDefault()?.Barcode,
                Price = p.ProductVariants?.FirstOrDefault()?.Price,
                BrandId = p.BrandId,
                CategoryId = p.CategoryId,
                ImageUrl = p.ProductImages.OrderBy(i => i.Order).FirstOrDefault()?.ImageUrl
            }).ToList();
        }
    }
}
