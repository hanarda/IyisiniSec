using Microsoft.AspNetCore.Http;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class CreateCategoryDto
    {
        public string CategoryName { get; set; }
        public string? ParentId { get; set; }
        public IFormFile? ImageFile { get; set; }
    }
}
