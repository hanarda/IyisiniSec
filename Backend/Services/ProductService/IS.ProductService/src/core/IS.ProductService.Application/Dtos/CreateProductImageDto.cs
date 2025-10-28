using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class CreateProductImageDto
    {
        public string ProductId { get; set; }
        public string ImageUrl { get; set; }
        public int Order { get; set; }
    }
}
