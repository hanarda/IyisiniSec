using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using IS.ProductService.Persistence.Context;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Repositories.SQL
{
    public class UnitOfWork : IUnitOfWork
    {
        public IWriteRepositorySQL<Product> Products { get; }
        public IWriteRepositorySQL<Category> Categories { get; }
        public IWriteRepositorySQL<Brand> Brands { get; }
        public IWriteRepositorySQL<ProductVariants> ProductVariants { get; }
        
        private readonly PostgreDBContext _context;
        private bool disposedValue;

        public UnitOfWork(IWriteRepositorySQL<Product> products, IWriteRepositorySQL<Category> categories, 
            IWriteRepositorySQL<Brand> brands, IWriteRepositorySQL<ProductVariants> productVariants, PostgreDBContext context)
        {
            Products = products;
            Categories = categories;
            Brands = brands;
            ProductVariants = productVariants;
            _context = context;
        }

        public async Task<int> SaveChangesAsync(CancellationToken cancellationToken = default)
        {
            return await _context.SaveChangesAsync(cancellationToken);
        }

        protected virtual void Dispose(bool disposing)
        {
            if (!disposedValue)
            {
                if (disposing)
                {
                    // TODO: dispose managed state (managed objects)
                }

                // TODO: free unmanaged resources (unmanaged objects) and override finalizer
                // TODO: set large fields to null
                disposedValue = true;
            }
        }

        // // TODO: override finalizer only if 'Dispose(bool disposing)' has code to free unmanaged resources
        // ~UnitOfWork()
        // {
        //     // Do not change this code. Put cleanup code in 'Dispose(bool disposing)' method
        //     Dispose(disposing: false);
        // }

        public void Dispose()
        {
            // Do not change this code. Put cleanup code in 'Dispose(bool disposing)' method
            Dispose(disposing: true);
            GC.SuppressFinalize(this);
        }
    }
}
