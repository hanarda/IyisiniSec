using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class ProductCSVDto
    {
        public string Name { get; set; }
        public string Description { get; set; }
        public decimal Price { get; set; }
        public string Category { get; set; }
        public List<string> ImageUrls { get; set; }
        public string IngredientsJson { get; set; }
        public string NutritionFactsJson { get; set; }
    }
}
