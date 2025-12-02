using IS.ProductService.Domain.Entities.Commons;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Domain.Entities
{
    public class Product : BaseEntity
    {
        public string Barcode { get; set; } = default!;
        public string ProductName { get; set; } = default!;
        public decimal? Price { get; set; }
        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
        public bool IsFinal { get; set; }

        public string BrandId { get; set; } = default!;
        public string CategoryId { get; set; } = default!;

        public Category Category { get; set; }
        public Brand Brand { get; set; }
        public List<ProductImage> ProductImages { get; set; }
    }
}
