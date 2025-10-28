using IS.ProductService.Domain.Entities.Commons;
using MongoDB.Driver;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Linq.Expressions;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.IRepositories.NoSQL
{
    public interface IReadRepositoryNoSQL<T> where T : BaseEntity
    {
        Task<T?> GetByIdAsync(string id);
        Task<T?> GetAsync(Expression<Func<T, bool>> predicate);
        Task<IEnumerable<T>> FindAsync(Expression<Func<T, bool>> predicate);
        Task<IEnumerable<T>> FindAsync(FilterDefinition<T> filter);
        Task<IEnumerable<T>> GetAllAsync();
        Task<List<T>> GetByIdsAsync(IEnumerable<string> ids);
    }

}
