using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Ingredients.Command
{
    public class UpdateProductIngredientsCommand : IRequest
    {
        public string Id { get; set; }
        public string ProductId { get; set; }
        public List<Ingredient> Ingredients { get; set; }
    }
}
