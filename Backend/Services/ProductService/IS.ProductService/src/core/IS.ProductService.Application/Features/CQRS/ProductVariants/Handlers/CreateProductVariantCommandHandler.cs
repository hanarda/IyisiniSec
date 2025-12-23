using AutoMapper;
using IS.ProductService.Application.Features.CQRS.ProductVariants.Commands;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.ProductVariants.Handlers
{
    public class CreateProductVariantCommandHandler : IRequestHandler<CreateProductVariantCommand>
    {
        private readonly IWriteRepositorySQL<Domain.Entities.ProductVariants> _writeRepository;
        private readonly IUnitOfWork _unitOfWork;
        private readonly IMapper _mapper;

        public CreateProductVariantCommandHandler(IWriteRepositorySQL<Domain.Entities.ProductVariants> writeRepository, IUnitOfWork unitOfWork, IMapper mapper)
        {
            _writeRepository = writeRepository;
            _unitOfWork = unitOfWork;
            _mapper = mapper;
        }

        public async Task Handle(CreateProductVariantCommand request, CancellationToken cancellationToken)
        {
            var variant = _mapper.Map<Domain.Entities.ProductVariants>(request);
            await _writeRepository.AddAsync(variant);
            await _unitOfWork.SaveChangesAsync(cancellationToken);
        }
    }
}
