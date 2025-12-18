using IS.ProductService.Application.Features.CQRS.ProductVariants.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.ProductVariants.Queries
{
    public class GetVariantsByProductIdQuery : IRequest<List<GetVariantsByProductIdQueryResult>>
    {
        public string ProductId { get; set; }

        public GetVariantsByProductIdQuery(string productId)
        {
            ProductId = productId;
        }
    }
}
