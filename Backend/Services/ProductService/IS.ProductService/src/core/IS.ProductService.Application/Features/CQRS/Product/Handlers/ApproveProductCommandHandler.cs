using IS.ProductService.Application.Features.CQRS.Product.Commands;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using System.Threading;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class ApproveProductCommandHandler : IRequestHandler<ApproveProductCommand>
    {
        private readonly IReadRepositorySQL<Domain.Entities.Product> _readRepository;
        private readonly IWriteRepositorySQL<Domain.Entities.Product> _writeRepository;
        private readonly IUnitOfWork _unitOfWork;

        public ApproveProductCommandHandler(
            IReadRepositorySQL<Domain.Entities.Product> readRepository,
            IWriteRepositorySQL<Domain.Entities.Product> writeRepository,
            IUnitOfWork unitOfWork)
        {
            _readRepository = readRepository;
            _writeRepository = writeRepository;
            _unitOfWork = unitOfWork;
        }

        public async Task Handle(ApproveProductCommand request, CancellationToken cancellationToken)
        {
            var product = await _readRepository.GetByIdAsync(request.Id);
            if (product != null)
            {
                product.IsFinal = true;
                _writeRepository.Update(product);
                await _unitOfWork.SaveChangesAsync(cancellationToken);
            }
        }
    }
}
