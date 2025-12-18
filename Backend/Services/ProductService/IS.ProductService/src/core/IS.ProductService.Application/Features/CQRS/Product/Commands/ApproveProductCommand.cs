using MediatR;

namespace IS.ProductService.Application.Features.CQRS.Product.Commands
{
    public class ApproveProductCommand : IRequest
    {
        public string Id { get; set; }

        public ApproveProductCommand(string id)
        {
            Id = id;
        }
    }
}
