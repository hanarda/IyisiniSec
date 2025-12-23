using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Domain.Entities;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.IRepositories.SQL
{
    public interface IUnitOfWork : IDisposable
    {
        IWriteRepositorySQL<Product> Products { get; }
        IWriteRepositorySQL<Category> Categories { get; }
        IWriteRepositorySQL<Brand> Brands { get; }
        IWriteRepositorySQL<ProductVariants> ProductVariants { get; }

        Task<int> SaveChangesAsync(CancellationToken cancellationToken = default);
    }
}
