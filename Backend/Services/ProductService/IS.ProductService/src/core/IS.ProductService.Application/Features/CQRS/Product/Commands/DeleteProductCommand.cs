using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Commands
{
    public class DeleteProductCommand : IRequest
    {
        public string ProductId { get; set; }

        public DeleteProductCommand(string productId)
        {
            ProductId = productId;
        }
    }
}
