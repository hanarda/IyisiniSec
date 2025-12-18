using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Results
{
    public class GetProductsByRecursiveCategoryIdQueryResult
    {
        public string Id { get; set; }
        public string ProductName { get; set; }
        public decimal? Price { get; set; }
        public string BrandName { get; set; }
        public string PrimaryImageUrl { get; set; }
    }
}
