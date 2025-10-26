using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Brand.Results
{
    public class GetAllBrandsQueryResult
    {
        public string Id { get; set; }
        public string BrandName { get; set; }
    }
}
