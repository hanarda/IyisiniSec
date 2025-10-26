using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Results
{
    public class GetAllParentCategoriesQueryResult
    {
        public string Id { get; set; }
        public string CategoryName { get; set; }
        public string ImageUrl { get; set; }
    }
}
