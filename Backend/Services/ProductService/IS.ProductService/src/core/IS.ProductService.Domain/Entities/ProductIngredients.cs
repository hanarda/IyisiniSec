using IS.ProductService.Domain.Entities.Commons;
using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Domain.Entities
{
    public class ProductIngredients : BaseEntity
    {
        public string ProductId { get; set; }
        public List<Ingredient> Ingredients { get; set; }
        public DateTime LastUpdatedAt { get; set; }
    }

    public class Ingredient
    {
        public string Name { get; set; } = default!;
        public decimal? Percentage { get; set; }
        public string? ECode { get; set; }
        public List<Ingredient>? SubIngredients { get; set; }
    }

}
