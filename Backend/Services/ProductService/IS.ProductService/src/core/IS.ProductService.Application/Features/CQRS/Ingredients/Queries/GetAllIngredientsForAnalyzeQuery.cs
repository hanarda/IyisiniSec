using IS.ProductService.Application.Features.CQRS.Ingredients.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Ingredients.Queries
{
    public class GetAllIngredientsForAnalyzeQuery : IRequest<List<GetAllIngredientsForAnalyzeQueryResult>>
    {
        public GetAllIngredientsForAnalyzeQuery(List<string> productIds)
        {
            ProductIds = productIds;
        }

        public List<string> ProductIds { get; set; }
    }
}
