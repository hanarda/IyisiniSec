using IS.ProductService.Application.Features.CQRS.Product.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Queries
{
    public class GetProductDetailsQuery : IRequest<GetProductDetailsQueryResult>
    {
        public string Id { get; set; }

        public GetProductDetailsQuery(string id)
        {
            Id = id;
        }
    }
}
