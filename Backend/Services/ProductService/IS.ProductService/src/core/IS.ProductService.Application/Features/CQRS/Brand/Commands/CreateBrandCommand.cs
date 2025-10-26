using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Brand.Commands
{
    public class CreateBrandCommand : IRequest
    {
        public string BrandName { get; set; }
    }
}
