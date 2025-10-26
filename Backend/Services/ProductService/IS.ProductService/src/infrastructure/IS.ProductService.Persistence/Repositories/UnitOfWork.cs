using IS.ProductService.Application.IRepositories;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Domain.Entities;
using IS.ProductService.Persistence.Context;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Repositories
{
    public class UnitOfWork : IUnitOfWork
    {
        public IWriteRepositorySQL<Product> Products { get; }
        public IWriteRepositorySQL<Category> Categories { get; }
        public IWriteRepositorySQL<Brand> Brands { get; }
        
        private readonly PostgreDBContext _context;

        public UnitOfWork(IWriteRepositorySQL<Product> products, IWriteRepositorySQL<Category> categories, IWriteRepositorySQL<Brand> brands, 
                                PostgreDBContext context)
        {
            Products = products;
            Categories = categories;
            Brands = brands;
            _context = context;
        }

        public async Task<int> SaveChangesAsync(CancellationToken cancellationToken = default)
        {
            return await _context.SaveChangesAsync(cancellationToken);
        }
    }
}
