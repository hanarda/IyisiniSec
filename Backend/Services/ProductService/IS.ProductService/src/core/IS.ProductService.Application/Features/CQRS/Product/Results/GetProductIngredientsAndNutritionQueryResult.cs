using IS.ProductService.Application.Dtos;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Results
{
    public class GetProductIngredientsAndNutritionQueryResult
    {
        public string ProductId { get; set; }
        public List<IngredientDto> Ingredients { get; set; }
        public ProductNutritionFactsDto NutritionFacts { get; set; }
    }
}
