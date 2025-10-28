using IS.ProductService.Application.Features.CQRS.NutritionFacts.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.NutritionFacts.Queries
{
    public class GetAllNutritionFactsForAnalyzeQuery : IRequest<List<GetAllNutritionFactsForAnalyzeQueryResult>>
    {
        public List<string> ProductIds { get; set; }

        public GetAllNutritionFactsForAnalyzeQuery(List<string> productIds)
        {
            ProductIds = productIds;
        }
    }
}
