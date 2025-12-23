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
    public class GetAllProductsQueryHandler : IRequestHandler<GetAllProductsQuery, List<GetAllProductsQueryResult>>
    {
        private readonly IReadRepositorySQL<Domain.Entities.Product> _readRepository;

        public GetAllProductsQueryHandler(IReadRepositorySQL<Domain.Entities.Product> readRepository)
        {
            _readRepository = readRepository;
        }

        public async Task<List<GetAllProductsQueryResult>> Handle(GetAllProductsQuery request, CancellationToken cancellationToken)
        {
            var queryable = _readRepository.Table
                .Include(p => p.ProductImages)
                .Include(p => p.ProductVariants)
                .AsNoTracking();

            var products = await queryable
                .Where(p => p.IsFinal == true)
                .OrderByDescending(p => p.CreatedAt)
                .Skip((request.CurrentPage - 1) * request.Size)
                .Take(request.Size)
                .ToListAsync(cancellationToken);

            return products.Select(p => new GetAllProductsQueryResult
            {
                Id = p.Id,
                ProductName = p.ProductName,
                Barcode = p.ProductVariants.FirstOrDefault()?.Barcode,
                Price = p.ProductVariants.FirstOrDefault()?.Price,
                BrandId = p.BrandId,
                CategoryId = p.CategoryId,
                ImageUrl = p.ProductImages.OrderBy(i => i.Order).FirstOrDefault()?.ImageUrl
            }).ToList();
        }
    }
}
