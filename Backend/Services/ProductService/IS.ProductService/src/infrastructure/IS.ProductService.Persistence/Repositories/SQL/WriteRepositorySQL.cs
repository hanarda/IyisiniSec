using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Domain.Entities.Commons;
using IS.ProductService.Persistence.Context;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Repositories.SQL
{
    public class WriteRepositorySQL<T> : IWriteRepositorySQL<T> where T : BaseEntity
    {
        private readonly PostgreDBContext _context;

        public WriteRepositorySQL(PostgreDBContext context)
        {
            _context = context;
        }

        public async Task AddAsync(T entity)
        {
            await _context.Set<T>().AddAsync(entity);
        }

        public async Task AddRangeAsync(List<T> entities)
        {
            await _context.Set<T>().AddRangeAsync(entities);
        }

        public void Delete(T entity)
        {
            _context.Set<T>().Remove(entity);
        }

        public void DeleteRange(IEnumerable<T> entities)
        {
            _context.Set<T>().RemoveRange(entities);
        }

        public void Update(T entity)
        {
            _context.Set<T>().Update(entity);
        }
    }
}
