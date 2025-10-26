using IS.ProductService.Domain.Entities;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.IRepositories.SQL.Specifics
{
    public interface IProductRepository
    {
        Task<IEnumerable<Product>> GetProductsByRecursiveCategoryIdAsync(string categoryId);
    }
}
