using IS.ProductService.Application.Dtos;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Results
{
    public class GetProductDetailsQueryResult
    {
        public string Id { get; set; }
        public string Barcode { get; set; }
        public string ProductName { get; set; }
        public decimal? Price { get; set; }
        public string BrandId { get; set; }
        public string CategoryId { get; set; }
        public bool IsFinal { get; set; }
        public List<string> ImageUrls { get; set; }

        public List<IngredientDto> Ingredients { get; set; }
        public ProductNutritionFactsDto NutritionFacts { get; set; }
    }

    public class ProductNutritionFactsDto
    {
        public string ServingSize { get; set; }
        public string PerPortion { get; set; }
        public double? Calories { get; set; }
        public double? Fat { get; set; }
        public double? SaturatedFat { get; set; }
        public double? TransFat { get; set; }
        public double? Carbohydrate { get; set; }
        public double? Fibre { get; set; }
        public double? Sugars { get; set; }
        public double? Protein { get; set; }
        public Dictionary<string, object>? ExtraFields { get; set; }
    }
}
