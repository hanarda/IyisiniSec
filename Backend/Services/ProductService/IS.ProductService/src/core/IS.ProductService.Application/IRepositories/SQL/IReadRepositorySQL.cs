using IS.ProductService.Domain.Entities.Commons;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Linq.Expressions;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.IRepositories.SQL
{
    public interface IReadRepositorySQL<T> : IRepository<T> where T : BaseEntity
    {
        IQueryable<T> Table { get; }
        Task<T?> GetByIdAsync(string id);
        Task<T?> GetSingleAsync(Expression<Func<T, bool>> predicate);
        Task<bool> AnyAsync(Expression<Func<T, bool>> predicate);
    }
}
