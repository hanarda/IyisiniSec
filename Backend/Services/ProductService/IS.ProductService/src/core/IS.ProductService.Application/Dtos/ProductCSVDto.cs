using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class ProductCsvModel
    {
        public string Barcode { get; set; }
        public string ProductName { get; set; }
        public decimal? Price { get; set; }
        public string BrandId { get; set; }
        public string CategoryId { get; set; }
        public string Ingredients { get; set; }
        public string NutritionFacts { get; set; }
    }
}
