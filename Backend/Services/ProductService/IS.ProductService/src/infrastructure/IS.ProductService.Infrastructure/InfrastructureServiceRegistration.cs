using IS.ProductService.Application.Abstractions;
using IS.ProductService.Infrastructure.Jobs;
using Microsoft.Extensions.DependencyInjection;
using Hangfire;
using Hangfire.Mongo;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Infrastructure
{
    public static class InfrastructureServiceRegistration
    {
        public static void AddInfrastructureServices(this IServiceCollection services)
        {
            services.AddScoped<IProductCsvProcessor,ProductCsvProcessor>();
            services.AddScoped<IMongoDataProcessor, MongoDataProcessor>();

            //services.AddHangfire(config => config
            //            .SetDataCompatibilityLevel(CompatibilityLevel.Version_180)
            //            .UseSimpleAssemblyNameTypeSerializer()
            //            .UseRecommendedSerializerSettings()
            //            // Burası kritik: Job'ları nerede saklayacağınızı seçin.
            //            // Projenizde Mongo/Postgre olduğu için onlar için olan paketleri kurun
            //            // VEYA şimdilik test için MemoryStorage kullanın:
            //            .UseMemoryStorage());

            //// 2. Hangfire Sunucusunu (Job'ları çalıştıran işçi) ekle
            //services.AddHangfireServer();

        }
    }
}
