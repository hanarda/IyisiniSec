using IS.ProductService.Domain.Entities;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Ingredients.Results
{
    public class GetAllIngredientsForAnalyzeQueryResult
    {
        public string ProductId { get; set; }
        public List<Ingredient> Ingredients { get; set; }
    }
}
