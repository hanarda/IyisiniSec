using IS.ProductService.Application.Features.CQRS.Product.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Queries
{
    public class GetUserFavoriteProductsQuery : IRequest<List<GetUserFavoriteProductsQueryResult>>
    {
        public List<string> ProductIds { get; set; }

        public GetUserFavoriteProductsQuery(List<string> productIds)
        {
            ProductIds = productIds;
        }
    }
}
