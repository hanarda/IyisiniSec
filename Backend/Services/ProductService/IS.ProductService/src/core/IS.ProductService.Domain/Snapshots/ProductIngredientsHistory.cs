using IS.ProductService.Domain.Entities;
using IS.ProductService.Domain.Entities.Commons;
using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Domain.Snapshots
{
    public class ProductIngredientsHistory : BaseEntity
    {
        public string ProductId { get; set; }
        public int Version { get; set; }
        public bool IsCurrent { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
        public List<Ingredient> Ingredients { get; set; } = new List<Ingredient>();
        public DateTime LastUpdatedAt { get; set; } = DateTime.UtcNow;
    }
}
