using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class GetUserFavoriteProductsQueryHandler : IRequestHandler<GetUserFavoriteProductsQuery, List<GetUserFavoriteProductsQueryResult>>
    {
        private readonly IReadRepositorySQL<Domain.Entities.Product> _readRepository;

        public GetUserFavoriteProductsQueryHandler(IReadRepositorySQL<Domain.Entities.Product> readRepository)
        {
            _readRepository = readRepository;
        }

        public async Task<List<GetUserFavoriteProductsQueryResult>> Handle(GetUserFavoriteProductsQuery request, CancellationToken cancellationToken)
        {
            var products = await _readRepository.Table
                .Where(p => request.ProductIds.Contains(p.Id))
                .Include(p => p.Category)
                .Include(p => p.Brand)
                .Include(p => p.ProductImages)
                .AsSplitQuery()
                .AsNoTracking()
                .ToListAsync(cancellationToken);

            return products.Select(p => new GetUserFavoriteProductsQueryResult
            {
                Id = p.Id,
                ProductName = p.ProductName,
                CategoryName = p.Category.CategoryName,
                BrandName = p.Brand.BrandName,
                PrimaryImageUrl = p.ProductImages.OrderBy(pi => pi.Order).FirstOrDefault().ImageUrl
            }).ToList();
        }
    }
}
