using IS.ProductService.Domain.Entities.Commons;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Domain.Entities
{
    public class ProductImage : BaseEntity
    {
        public string ProductId { get; set; }
        public string ImageUrl { get; set; }
        public int Order { get; set; }
    }
}
