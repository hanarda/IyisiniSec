using IS.ProductService.Application.Features.CQRS.NutritionFacts.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.NutritionFacts.Queries
{
    public class GetNutritionFactsByProductIdQuery : IRequest<GetNutritionFactsByProductIdQueryResult>
    {
        public GetNutritionFactsByProductIdQuery(string productId)
        {
            ProductId = productId;
        }

        public string ProductId { get; set; }
    }
}
