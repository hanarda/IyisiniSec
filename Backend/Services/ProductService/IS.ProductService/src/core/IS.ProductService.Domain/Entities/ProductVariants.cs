using IS.ProductService.Domain.Entities.Commons;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Domain.Entities
{
    public class ProductVariants : BaseEntity
    {
        public string Barcode { get; set; } = default!;
        public decimal? Price { get; set; }
        public string? Weights { get; set; }

        public string ProductId { get; set; } 
        public Product Product { get; set; } = default!;
    }
}
