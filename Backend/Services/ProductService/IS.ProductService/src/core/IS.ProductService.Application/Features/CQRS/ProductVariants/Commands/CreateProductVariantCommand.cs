using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.ProductVariants.Commands
{
    public class CreateProductVariantCommand : IRequest
    {
        public string ProductId { get; set; }
        public string Barcode { get; set; }
        public string Weights { get; set; }
        public decimal? Price { get; set; }
    }
}
