using Amazon.Runtime;
using Amazon.S3;
using Hangfire;
using Hangfire.PostgreSql;
using IS.ProductService.Application.Abstractions;
using IS.ProductService.Infrastructure.Jobs;
using IS.ProductService.Infrastructure.Services;
using MassTransit;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Infrastructure
{
    public static class InfrastructureServiceRegistration
    {
        public static void AddInfrastructureServices(this IServiceCollection services, IConfiguration configuration)
        {
            services.AddScoped<IProductCsvProcessor, ProductCsvProcessor>();
            services.AddScoped<IMongoDataProcessor, MongoDataProcessor>();

            var connectionString = configuration.GetConnectionString("DefaultConnection");
            services.AddHangfire(config =>
            {
                config
                    .SetDataCompatibilityLevel(CompatibilityLevel.Version_180)
                    .UseSimpleAssemblyNameTypeSerializer()
                    .UseRecommendedSerializerSettings()
                    .UsePostgreSqlStorage(c => c.UseNpgsqlConnection(connectionString), 
                        new PostgreSqlStorageOptions
                        {
                            SchemaName = "hangfire",
                            PrepareSchemaIfNecessary = true,
                            QueuePollInterval = TimeSpan.FromSeconds(5)
                        });
            });

            services.AddHangfireServer();


            var r2Config = configuration.GetSection("R2Configuration");
            var accessKey = r2Config["AccessKey"];
            var secretKey = r2Config["SecretKey"];
            var serviceUrl = $"https://{r2Config["AccountId"]}.r2.cloudflarestorage.com";

            var s3Config = new AmazonS3Config
            {
                ServiceURL = serviceUrl,
                AuthenticationRegion = "auto"
            };

            var credentials = new BasicAWSCredentials(accessKey, secretKey);

            services.AddSingleton<IAmazonS3>(sp => new AmazonS3Client(credentials, s3Config));
            services.AddScoped<IImageService, CloudflareImageService>();


            services.AddMassTransit(configurator =>
            {

                configurator.UsingRabbitMq((context, cfg) =>
                {
                    cfg.Host(configuration["RabbitMQ"]);
                });
            });

        }
    }
}
