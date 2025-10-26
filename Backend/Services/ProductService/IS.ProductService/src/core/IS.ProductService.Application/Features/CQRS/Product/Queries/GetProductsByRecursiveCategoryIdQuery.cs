using IS.ProductService.Application.Features.CQRS.Product.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Queries
{
    public class GetProductsByRecursiveCategoryIdQuery : IRequest<List<GetProductsByRecursiveCategoryIdQueryResult>>
    {
        public GetProductsByRecursiveCategoryIdQuery(string categoryId)
        {
            CategoryId = categoryId;
        }

        public string CategoryId { get; set; }
    }
}
