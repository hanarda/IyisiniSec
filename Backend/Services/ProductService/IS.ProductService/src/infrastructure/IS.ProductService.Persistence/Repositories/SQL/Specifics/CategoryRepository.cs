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
    public class CategoryRepository : ICategoryRepository
    {
        private readonly PostgreDBContext _context;

        public CategoryRepository(PostgreDBContext context)
        {
            _context = context;
        }

        public async Task<List<Category>> GetCategoryBreadcrumbAsync(string categoryId)
        {
            var sql = $@"
                            WITH RECURSIVE ""CategoryPath"" AS (
                                -- 1. Anchor (Başlangıç): Ürünün kendi kategorisi
                                SELECT ""Id"", ""Name"", ""ParentCategoryId"", 1 AS ""Level""
                                FROM ""Categories""
                                WHERE ""Id"" = {categoryId}

                                UNION ALL

                                -- 2. Recursive (Özyineli): Bir üst parent'ı bul
                                SELECT c.""Id"", c.""Name"", c.""ParentCategoryId"", cp.""Level"" + 1
                                FROM ""Categories"" c
                                JOIN ""CategoryPath"" cp ON c.""Id"" = cp.""ParentCategoryId""
                            )
                            -- 3. Sonuç: Yolu seç ve 'Level'a göre ters sırala (Kök -> Çocuk)
                            SELECT ""Id"", ""Name""
                            FROM ""CategoryPath""
                            ORDER BY ""Level"" DESC;
                        ";

            var categories = await _context.Categories
                                           .FromSqlInterpolated($"{sql}")
                                           .AsNoTracking()
                                           .ToListAsync();

            return categories;
        }
    }
}
