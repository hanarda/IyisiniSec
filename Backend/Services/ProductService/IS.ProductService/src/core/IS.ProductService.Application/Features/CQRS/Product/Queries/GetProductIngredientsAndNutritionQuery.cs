using IS.ProductService.Application.Features.CQRS.Product.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Queries
{
    public class GetProductIngredientsAndNutritionQuery : IRequest<GetProductIngredientsAndNutritionQueryResult>
    {
        public string ProductId { get; set; }

        public GetProductIngredientsAndNutritionQuery(string productId)
        {
            ProductId = productId;
        }
    }
}
