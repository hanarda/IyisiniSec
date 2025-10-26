using IS.ProductService.Domain.Entities.Commons;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.IRepositories
{
    public interface IRepository<T> where T: BaseEntity
    {
    }
}
