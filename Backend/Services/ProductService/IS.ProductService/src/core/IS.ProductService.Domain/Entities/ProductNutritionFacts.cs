using IS.ProductService.Domain.Entities.Commons;
using MongoDB.Bson;
using MongoDB.Bson.Serialization.Attributes;
using System;
using System.Collections.Generic;


public class ProductNutritionFacts : BaseEntity
{
    public string ProductId { get; set; }
    public string ServingSize { get; set; } = "100g/ml";
    public string PerPortion { get; set; }
    public DateTime LastUpdatedAt { get; set; } = DateTime.UtcNow;

    public double? Calories { get; set; }       /// Kalori (kcal)
    public double? Fat { get; set; }            /// Toplam Yağ (g)
    public double? SaturatedFat { get; set; }   /// Doymuş Yağ (g) (Toplam Yağın bir parçası)
    public double? TransFat { get; set; }       /// Trans Yağ (g) (Toplam Yağın bir parçası)
    public double? Carbohydrate { get; set; }   /// Toplam Karbonhidrat (g)
    public double? Fibre { get; set; }          /// Lif (g) 
    public double? Sugars { get; set; }         /// Toplam Şeker (g) (Toplam Karbonhidratın bir parçası)
    public double? Protein { get; set; }

    [BsonExtraElements]
    public Dictionary<string, object>? ExtraFields { get; set; }
}