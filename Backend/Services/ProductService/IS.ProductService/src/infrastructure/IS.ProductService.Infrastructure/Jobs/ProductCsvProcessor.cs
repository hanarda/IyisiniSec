using AutoMapper;
using CsvHelper;
using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using IS.ProductService.Domain.Snapshots;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Logging;
using System;
using System.Collections.Generic;
using System.Formats.Asn1;
using System.Globalization;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Infrastructure.Jobs
{
    public class ProductCsvProcessor : IProductCsvProcessor
    {
        private readonly IServiceScopeFactory _scopeFactory;

        public ProductCsvProcessor(IServiceScopeFactory scopeFactory)
        {
            _scopeFactory = scopeFactory;
        }

        public async Task ProcessFile(string filePath)
        {
            throw new NotImplementedException();
            // 1. Kapsam (Scope) Yarat
            // Arka plan job'ları için DbContext/Repo'ları almak için bu şarttır
            //using (var scope = _scopeFactory.CreateScope())
            //{
            //    var productRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositorySQL<Domain.Entities.Product>>();
            //    var imageRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositorySQL<ProductImage>>();

            //    var ingredientsRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositoryNoSQL<ProductIngredients>>();
            //    var nutritionRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositoryNoSQL<ProductNutritionFacts>>();
            //    var ingredientHistoryRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositoryNoSQL<ProductIngredientsHistory>>();
            //    var nutritionHistoryRepo = scope.ServiceProvider.GetRequiredService<IWriteRepositoryNoSQL<ProductNutritionFactsHistory>>();

            //    var mongoUnitOfWork = scope.ServiceProvider.GetRequiredService<IMongoUnitOfWork>();
            //    var unitOfWork = scope.ServiceProvider.GetRequiredService<IUnitOfWork>();

            //    var logger = scope.ServiceProvider.GetRequiredService<ILogger<ProductCsvProcessor>>();
            //    var mapper = scope.ServiceProvider.GetRequiredService<IMapper>();

            //    // 2. CSV'yi Oku ve Hata Kontrolü Yap
            //    var productsToCreate = new List<Domain.Entities.Product>();
            //    var errorLogs = new List<string>();
            //    int rowNumber = 1;

            //    using (var reader = new StreamReader(filePath))
            //    using (var csv = new CsvReader(reader, CultureInfo.InvariantCulture))
            //    {
            //        var records = csv.GetRecords<ProductCsvModel>(); // CSV modelinizi okuyun

            //        foreach (var record in records)
            //        {
            //            rowNumber++;
            //            try
            //            {
            //                // Validasyon ve map'leme
            //                // Burada validasyon kütüphanesi (FluentValidation) kullanmak en iyisidir
            //                if (string.IsNullOrWhiteSpace(record.ProductName))
            //                    throw new Exception("Ürün adı boş olamaz.");

            //                var newProduct = mapper.Map<Domain.Entities.Product>(record);
            //                newProduct.Status = ProductStatus.Active;
            //                productsToCreate.Add(newProduct);
            //            }
            //            catch (Exception ex)
            //            {
            //                // Hatalı satırı logla, ama işleme devam et
            //                errorLogs.Add($"Satır {rowNumber}: {ex.Message}");
            //            }
            //        }
            //    }

            //    if (!productsToCreate.Any())
            //    {
            //        // Adm_notificationService.Notify(adminUserId, "CSV dosyasında işlenecek geçerli ürün bulunamadı.");
            //        return;
            //    }

            //    // 3. Postgre'ye TOPLU EKLEME (BULK INSERT)
            //    // 10.000 satır için tek bir veritabanı işlemi
            //    await productRepo.AddRangeAsync(productsToCreate);
            //    await productRepo.SaveChangesAsync(); // Tek bir Postgre transaction'ı

            //    // 4. Mongo'ya TOPLU EKLEME (BULK INSERT)
            //    try
            //    {
            //        // Başarılıyla eklenen ürünlerin ID'lerini al
            //        var successfulProductIds = productsToCreate.Select(p => p.Id).ToList();

            //        // Mongo document listelerini hazırla
            //        var ingredientsDocs = mapper.Map<List<ProductIngredients>>(productsToCreate);
            //        var nutritionDocs = mapper.Map<List<ProductNutritionFacts>>(productsToCreate);
            //        // ... History document'leri

            //        // Listelerdeki ProductId'leri set et (eğer mapper yapmadıysa)
            //        for (int i = 0; i < ingredientsDocs.Count; i++)
            //        {
            //            ingredientsDocs[i].ProductId = successfulProductIds[i];
            //            nutritionDocs[i].ProductId = successfulProductIds[i];
            //        }

            //        // Tek bir Mongo Transaction'ı başlat
            //        await uowNoSql.BeginTransactionAsync();

            //        await ingredientsRepo.AddRangeAsync(ingredientsDocs);
            //        await nutritionRepo.AddRangeAsync(nutritionDocs);
            //        // ... diğer History repoları

            //        await uowNoSql.CommitAsync();
            //    }
            //    catch (Exception ex)
            //    {
            //        await uowNoSql.AbortAsync();
            //        logger.LogCritical(ex, "CSV Toplu İşlemi: Postgre başarılı AMA Mongo BAŞARISIZ OLDU. Toplu SAGA'yı manuel tetikle.");
            //        // Burada da SAGA desenine ihtiyacınız var.
            //        // Başarısız olan TÜM BATCH'i yeniden deneyecek TEK BİR job tetikleyebilirsiniz.
            //        // _backgroundJobClient.Enqueue<IMongoBatchProcessor>(...);
            //    }

            //    // 5. Admin'i Bilgilendir
            //    // _notificationService.Notify(adminUserId, 
            //    //    $"{productsToCreate.Count} ürün başarıyla eklendi. {errorLogs.Count} satırda hata oluştu.", 
            //    //    errorLogs);
            //}
        }
    }
}
