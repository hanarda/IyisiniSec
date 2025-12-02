using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Dtos
{
    public class IngredientDto
    {
        public string Name { get; set; } = default!;
        public decimal? Percentage { get; set; }
        public string? ECode { get; set; }

        public List<SubIngredientDto>? SubIngredients { get; set; }
    }
}
