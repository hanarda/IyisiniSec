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
    public class ProductNutritionFactsHistory : BaseEntity
    {
        public string ProductId { get; set; }
        public int Version { get; set; }
        public bool IsCurrent { get; set; }
        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;

        public string ServingSize { get; set; } = "100g/ml";
        public string? PerPortion { get; set; }
        public double? Calories { get; set; }
        public double? Fat { get; set; }
        public double? SaturatedFat { get; set; }
        public double? TransFat { get; set; }
        public double? Carbohydrate { get; set; }
        public double? Fibre { get; set; }
        public double? Sugars { get; set; }
        public double? Protein { get; set; }

        [BsonExtraElements]
        public Dictionary<string, object>? ExtraFields { get; set; }
        public DateTime LastUpdatedAt { get; set; } = DateTime.UtcNow;
    }
}
