using IS.ProductService.Application.Features.CQRS.Category.Queries;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System.Threading;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Handlers
{
    public class GetCategoryCountQueryHandler : IRequestHandler<GetCategoryCountQuery, int>
    {
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Category> _readRepository;

        public GetCategoryCountQueryHandler(IReadRepositorySQL<IS.ProductService.Domain.Entities.Category> readRepository)
        {
            _readRepository = readRepository;
        }

        public async Task<int> Handle(GetCategoryCountQuery request, CancellationToken cancellationToken)
        {
            return await _readRepository.Table.CountAsync(cancellationToken);
        }
    }
}
