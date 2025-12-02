using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Results
{
    public class GetAllProductsQueryResult
    {
        public string Id { get; set; }
        public string Barcode { get; set; }
        public string ProductName { get; set; }
        public decimal? Price { get; set; }
        public string BrandId { get; set; }
        public string CategoryId { get; set; }
        public bool IsFinal { get; set; }
        public string? ImageUrl { get; set; }
    }
}
