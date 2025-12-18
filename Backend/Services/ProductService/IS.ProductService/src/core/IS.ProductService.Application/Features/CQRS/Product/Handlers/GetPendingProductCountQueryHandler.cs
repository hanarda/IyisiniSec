using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System.Linq;
using System.Threading;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class GetPendingProductCountQueryHandler : IRequestHandler<GetPendingProductCountQuery, int>
    {
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Product> _readRepository;

        public GetPendingProductCountQueryHandler(IReadRepositorySQL<IS.ProductService.Domain.Entities.Product> readRepository)
        {
            _readRepository = readRepository;
        }

        public async Task<int> Handle(GetPendingProductCountQuery request, CancellationToken cancellationToken)
        {
            return await _readRepository.Table
                .Where(p => p.IsFinal == false)
                .CountAsync(cancellationToken);
        }
    }
}
