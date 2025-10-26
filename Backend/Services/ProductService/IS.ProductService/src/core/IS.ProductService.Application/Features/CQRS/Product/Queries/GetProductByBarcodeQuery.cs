using IS.ProductService.Application.Features.CQRS.Product.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Queries
{
    public class GetProductByBarcodeQuery : IRequest<GetProductByBarcodeQueryResult>
    {
        public GetProductByBarcodeQuery(string barcode)
        {
            Barcode = barcode;
        }

        public string Barcode { get; set; }
    }
}
