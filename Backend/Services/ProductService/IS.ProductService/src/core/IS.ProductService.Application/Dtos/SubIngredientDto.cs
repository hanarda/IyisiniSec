using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class SubIngredientDto
    {
        public string Name { get; set; } = default!;
        public decimal? Percentage { get; set; }
        public string? ECode { get; set; }
    }
}
