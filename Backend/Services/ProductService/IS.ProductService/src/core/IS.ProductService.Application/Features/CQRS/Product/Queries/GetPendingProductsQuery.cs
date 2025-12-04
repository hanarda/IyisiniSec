using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Queries
{
    public class GetPendingProductsQuery : IRequest<List<GetAllProductsQueryResult>>
    {
        public int CurrentPage { get; set; } = 1;
        public int Size { get; set; } = 10;
    }
}
