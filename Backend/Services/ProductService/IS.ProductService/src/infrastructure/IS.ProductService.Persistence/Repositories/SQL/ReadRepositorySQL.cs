using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities.Commons;
using IS.ProductService.Persistence.Context;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Repositories.SQL
{
    public class ReadRepositorySQL<T> : IReadRepositorySQL<T> where T : BaseEntity
    {
        private readonly PostgreDBContext _context;

        public ReadRepositorySQL(PostgreDBContext context)
        {
            _context = context;
        }

        public IQueryable<T> Table => _context.Set<T>().AsNoTracking();

        public Task<bool> AnyAsync(System.Linq.Expressions.Expression<Func<T, bool>> predicate)
        {
            return Table.AnyAsync(predicate);
        }

        public async Task<T?> GetByIdAsync(string id)
        {
            return await _context.Set<T>().FindAsync(id);
        }

        public Task<T?> GetSingleAsync(System.Linq.Expressions.Expression<Func<T, bool>> predicate)
        {
            return Table.FirstOrDefaultAsync(predicate);
        }
    }
}
