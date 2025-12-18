using MediatR;

namespace IS.ProductService.Application.Features.CQRS.Product.Queries
{
    public class GetPendingProductCountQuery : IRequest<int>
    {
    }
}
