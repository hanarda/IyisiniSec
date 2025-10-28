using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class CreateProductIngredientsDto
    {
        public string ProductId { get; set; }
        public List<IngredientDto> Ingredients { get; set; }
    }
}
