using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Application.IRepositories.SQL.Specifics;
using IS.ProductService.Persistence.Context;
using IS.ProductService.Persistence.Repositories.NoSQL;
using IS.ProductService.Persistence.Repositories.SQL;
using IS.ProductService.Persistence.Repositories.SQL.Specifics;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Options;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence
{
    public static class PersistenceServiceRegistration
    {
        public static void AddPersistenceServices(this IServiceCollection services, IConfiguration configuration)
        {

            services.AddDbContext<PostgreDBContext>(options =>
                options.UseNpgsql(configuration.GetConnectionString("DefaultConnection")));

            services.Configure<MongoDbSettings>(options =>
            {
                configuration.GetSection("Mongo").Bind(options);
            });

            services.AddSingleton<MongoDbContext>();

            services.AddScoped(typeof(IWriteRepositorySQL<>), typeof(WriteRepositorySQL<>));
            services.AddScoped(typeof(IReadRepositorySQL<>), typeof(ReadRepositorySQL<>));
            services.AddScoped<IProductRepository, ProductRepository>();
            services.AddScoped<ICategoryRepository, CategoryRepository>();

            services.AddScoped(typeof(IWriteRepositoryNoSQL<>), typeof(WriteRepositoryNoSQL<>));
            services.AddScoped(typeof(IReadRepositoryNoSQL<>), typeof(ReadRepositoryNoSQL<>));

            services.AddScoped<IUnitOfWork, UnitOfWork>();
            services.AddScoped<IMongoUnitOfWork, MongoUnitOfWork>();
        }
    }
}
