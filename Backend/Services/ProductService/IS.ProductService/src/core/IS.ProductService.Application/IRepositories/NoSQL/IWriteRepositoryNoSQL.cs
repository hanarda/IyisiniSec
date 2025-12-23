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
    public interface IWriteRepositoryNoSQL<T> where T : BaseEntity
    {
        Task AddAsync(T entity, IClientSessionHandle session = null);
        Task AddManyAsync(IEnumerable<T> entities, IClientSessionHandle session = null);
        Task<ReplaceOneResult> UpdateAsync(string id, T entity, IClientSessionHandle session = null);
        Task<DeleteResult> DeleteAsync(string id, IClientSessionHandle session = null);
        Task<DeleteResult> DeleteRangeAsync(Expression<Func<T, bool>> predicate, IClientSessionHandle session = null);
    }
}
