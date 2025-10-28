using IS.ProductService.Application.Dtos;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Commands
{
    public class CreateAdminProductCommand : IRequest
    {
        public string Barcode { get; set; } 
        public string ProductName { get; set; } 
        public decimal? Price { get; set; }
        public string BrandId { get; set; }  
        public string CategoryId { get; set; } 
        public bool IsFinal { get; set; } = true;

        public CreateProductIngredientsDto Ingredients { get; set; }
        public CreateProductNutritionFactsDto NutritionFacts { get; set; }
        public List<CreateProductImageDto> ProductImages { get; set; }
    }
}
