using IS.ProductService.Domain.Entities;
using IS.ProductService.Domain.Snapshots;
using Microsoft.Extensions.Options;
using MongoDB.Driver;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Context
{
    public class MongoDbContext
    {
        private readonly IMongoDatabase _database;
        private readonly MongoDbSettings _settings;

        public IMongoClient Client { get; }
        public MongoDbContext(IOptions<MongoDbSettings> mongoDbSettings)
        {
            _settings = mongoDbSettings.Value; // Ayarları sınıf genelinde sakla

            Client = new MongoClient(_settings.ConnectionString);
            _database = Client.GetDatabase(_settings.DatabaseName);
        }

        public IMongoCollection<T> GetCollection<T>() where T : class
        {
            return _database.GetCollection<T>(typeof(T).Name);
        }

        public IMongoCollection<ProductIngredients> ProductIngredients
            => _database.GetCollection<ProductIngredients>("ProductIngredients");

        public IMongoCollection<ProductIngredientsHistory> ProductIngredientsHistory
            => _database.GetCollection<ProductIngredientsHistory>("ProductIngredientsHistory");

        public IMongoCollection<ProductNutritionFacts> ProductNutritionFacts
            => _database.GetCollection<ProductNutritionFacts>("ProductNutritionFacts");

        public IMongoCollection<ProductNutritionFactsHistory> ProductNutritionFactsHistory
            => _database.GetCollection<ProductNutritionFactsHistory>("ProductNutritionFactsHistory");
    }


    public class MongoDbSettings
    {
        public const string SectionName = "Mongo";
        public string ConnectionString { get; set; } = null!;
        public string DatabaseName { get; set; } = null!;
    }
}
