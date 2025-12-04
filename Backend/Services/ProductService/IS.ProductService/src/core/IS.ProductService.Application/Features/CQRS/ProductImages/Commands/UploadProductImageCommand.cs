using MediatR;
using Microsoft.AspNetCore.Http;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.ProductImages.Commands
{
    public class UploadProductImageCommand : IRequest
    {
        public string ProductId { get; set; }
        public IFormFile Image { get; set; }
    }
}
