using Hangfire;
using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.Features.CQRS.Product.Commands;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class CreateProductsWithCSVCommandHandler : IRequestHandler<CreateProductsWithCSVCommand>
    {
        public Task Handle(CreateProductsWithCSVCommand request, CancellationToken cancellationToken)
        {
            BackgroundJob.Enqueue<IProductCsvProcessor>(x => x.ProcessCsv(request.FilePath));
            return Task.CompletedTask;
        }
    }
}
