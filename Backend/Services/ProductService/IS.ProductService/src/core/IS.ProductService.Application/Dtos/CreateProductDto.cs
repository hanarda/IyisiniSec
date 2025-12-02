using Microsoft.AspNetCore.Http;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class CreateProductDto
    {
        public string Barcode { get; set; }
        public string ProductName { get; set; }
        public decimal? Price { get; set; }
        public string BrandId { get; set; }
        public string CategoryId { get; set; }
        public bool IsFinal { get; set; } = true;

        public IFormFileCollection? Images { get; set; }
        public CreateProductIngredientsDto Ingredients { get; set; }
        public CreateProductNutritionFactsDto NutritionFacts { get; set; }
    }
}
