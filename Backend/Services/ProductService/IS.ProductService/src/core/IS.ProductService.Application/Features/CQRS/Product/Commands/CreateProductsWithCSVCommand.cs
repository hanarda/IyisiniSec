using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Commands
{
    public class CreateProductsWithCSVCommand : IRequest
    {
        public Stream FileStream { get; set; }
    }
}
