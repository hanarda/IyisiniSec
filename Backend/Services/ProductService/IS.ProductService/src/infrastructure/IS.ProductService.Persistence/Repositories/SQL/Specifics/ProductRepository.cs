using IS.ProductService.Application.IRepositories.SQL.Specifics;
using IS.ProductService.Domain.Entities;
using IS.ProductService.Persistence.Context;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Repositories.SQL.Specifics
{
    public class ProductRepository : IProductRepository
    {
        private readonly PostgreDBContext _context;

        public ProductRepository(PostgreDBContext context)
        {
            _context = context;
        }

        public async Task<IEnumerable<Product>> GetProductsByRecursiveCategoryIdAsync(string categoryId)
        {
            return await _context.Products
                                 .FromSqlInterpolated($@"
            WITH RECURSIVE ""CategoryHierarchy"" AS (
                SELECT ""Id"" FROM ""Categories"" WHERE ""Id"" = {categoryId}
                UNION ALL
                SELECT c.""Id"" FROM ""Categories"" c
                JOIN ""CategoryHierarchy"" ch ON c.""ParentId"" = ch.""Id""
            )
            SELECT p.*
            FROM ""Products"" p
            WHERE p.""CategoryId"" IN (SELECT ""Id"" FROM ""CategoryHierarchy"")
            AND p.""IsFinal"" = TRUE")
                                 .Include(p => p.ProductImages)
                                 .AsNoTracking()
                                 .ToListAsync();
        }
    }
}
