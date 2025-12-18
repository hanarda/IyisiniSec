using MediatR;

namespace IS.ProductService.Application.Features.CQRS.Category.Queries
{
    public class GetCategoryCountQuery : IRequest<int>
    {
    }
}
