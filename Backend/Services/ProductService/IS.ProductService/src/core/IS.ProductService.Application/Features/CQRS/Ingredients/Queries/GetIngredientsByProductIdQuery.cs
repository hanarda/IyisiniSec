using IS.ProductService.Application.Features.CQRS.Ingredients.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Ingredients.Queries
{
    public class GetIngredientsByProductIdQuery : IRequest<GetIngredientsByProductIdQueryResult>
    {
        public GetIngredientsByProductIdQuery(string productId)
        {
            ProductId = productId;
        }

        public string ProductId { get; set; }
    }
}
