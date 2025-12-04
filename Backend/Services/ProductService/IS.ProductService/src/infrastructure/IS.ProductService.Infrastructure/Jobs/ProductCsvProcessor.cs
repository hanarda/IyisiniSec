using CsvHelper;
using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Logging;
using Newtonsoft.Json;
using System.Globalization;

namespace IS.ProductService.Infrastructure.Jobs
{
    public class ProductCsvProcessor : IProductCsvProcessor
    {
        private readonly IServiceScopeFactory _scopeFactory;
        private readonly ILogger<ProductCsvProcessor> _logger;

        public ProductCsvProcessor(IServiceScopeFactory scopeFactory, ILogger<ProductCsvProcessor> logger)
        {
            _scopeFactory = scopeFactory;
            _logger = logger;
        }

        public async Task ProcessCsv(string filePath)
        {
            using (var scope = _scopeFactory.CreateScope())
            {
                var unitOfWork = scope.ServiceProvider.GetRequiredService<IUnitOfWork>();
                var mongoUnitOfWork = scope.ServiceProvider.GetRequiredService<IMongoUnitOfWork>();
                var ingredientsRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositoryNoSQL<ProductIngredients>>();
                var nutritionRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositoryNoSQL<ProductNutritionFacts>>();

                var productsToCreate = new List<Product>();
                var ingredientsToCreate = new List<ProductIngredients>();
                var nutritionToCreate = new List<ProductNutritionFacts>();

                try
                {
                    using (var reader = new StreamReader(filePath))
                    using (var csv = new CsvReader(reader, CultureInfo.InvariantCulture))
                    {
                        var records = csv.GetRecords<ProductCsvModel>();

                        foreach (var record in records)
                        {
                            var product = new Product
                            {
                                Barcode = record.Barcode,
                                ProductName = record.ProductName,
                                Price = record.Price,
                                BrandId = record.BrandId,
                                CategoryId = record.CategoryId,
                                IsFinal = false,
                                CreatedAt = DateTime.UtcNow
                            };
                            productsToCreate.Add(product);

                            // Parse Ingredients
                            if (!string.IsNullOrEmpty(record.Ingredients))
                            {
                                try
                                {
                                    var ingredientsList = JsonConvert.DeserializeObject<List<Ingredient>>(record.Ingredients);
                                    var productIngredients = new ProductIngredients
                                    {
                                        ProductId = product.Id,
                                        Ingredients = ingredientsList,
                                        LastUpdatedAt = DateTime.UtcNow
                                    };
                                    ingredientsToCreate.Add(productIngredients);
                                }
                                catch (Exception ex)
                                {
                                    _logger.LogError(ex, $"Error parsing ingredients for barcode {record.Barcode}");
                                }
                            }

                            // Parse NutritionFacts
                            if (!string.IsNullOrEmpty(record.NutritionFacts))
                            {
                                try
                                {
                                    var nutrition = JsonConvert.DeserializeObject<ProductNutritionFacts>(record.NutritionFacts);
                                    if (nutrition != null)
                                    {
                                        nutrition.ProductId = product.Id;
                                        nutrition.LastUpdatedAt = DateTime.UtcNow;
                                        nutritionToCreate.Add(nutrition);
                                    }
                                }
                                catch (Exception ex)
                                {
                                    _logger.LogError(ex, $"Error parsing nutrition facts for barcode {record.Barcode}");
                                }
                            }
                        }
                    }

                    if (productsToCreate.Any())
                    {
                        // 1. Save to SQL
                        await unitOfWork.Products.AddRangeAsync(productsToCreate);
                        await unitOfWork.SaveChangesAsync();

                        // 2. Save to Mongo
                        try
                        {
                            await mongoUnitOfWork.BeginTransactionAsync();

                            if (ingredientsToCreate.Any())
                            {
                                await ingredientsRepo.AddManyAsync(ingredientsToCreate, mongoUnitOfWork.Session);
                            }

                            if (nutritionToCreate.Any())
                            {
                                await nutritionRepo.AddManyAsync(nutritionToCreate, mongoUnitOfWork.Session);
                            }

                            await mongoUnitOfWork.CommitTransactionAsync();
                        }
                        catch (Exception ex)
                        {
                            await mongoUnitOfWork.AbortTransactionAsync();
                            _logger.LogCritical(ex, "CSV Bulk Operation: SQL successful BUT Mongo FAILED. Manual compensation needed.");
                            // In a real scenario, we might want to delete the SQL records or mark them as failed.
                            // For now, logging critical error.
                        }
                    }
                }
                catch (Exception ex)
                {
                    _logger.LogError(ex, "Error processing CSV file");
                    throw;
                }
                finally
                {
                    if (File.Exists(filePath))
                    {
                        File.Delete(filePath);
                    }
                }
            }
        }
    }
}
