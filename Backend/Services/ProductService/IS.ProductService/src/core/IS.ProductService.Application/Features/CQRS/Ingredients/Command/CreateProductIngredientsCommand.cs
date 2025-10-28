using IS.ProductService.Application.Dtos;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Ingredients.Command
{
    public class CreateProductIngredientsCommand : IRequest
    {
        public string ProductId { get; set; }
        public List<IngredientDto> Ingredients { get; set; }   
    }
}
