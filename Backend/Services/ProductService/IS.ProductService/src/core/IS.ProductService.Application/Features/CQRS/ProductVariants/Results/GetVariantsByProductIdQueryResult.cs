using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.ProductVariants.Results
{
    public class GetVariantsByProductIdQueryResult
    {
        public string Barcode { get; set; }
        public string Weights { get; set; }
        public decimal? Price { get; set; }
    }
}
