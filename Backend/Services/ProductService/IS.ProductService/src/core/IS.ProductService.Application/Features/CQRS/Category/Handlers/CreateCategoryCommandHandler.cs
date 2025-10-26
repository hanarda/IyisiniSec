using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Category.Commands;
using IS.ProductService.Application.IRepositories;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Handlers
{
    public class CreateCategoryCommandHandler : IRequestHandler<CreateCategoryCommand>
    {
        private readonly IWriteRepositorySQL<IS.ProductService.Domain.Entities.Category> _writeRepositorySQL;
        private readonly IUnitOfWork _unitOfWork;
        private readonly IMapper _mapper;

        public CreateCategoryCommandHandler(IWriteRepositorySQL<Domain.Entities.Category> writeRepositorySQL, IUnitOfWork unitOfWork, IMapper mapper)
        {
            _writeRepositorySQL = writeRepositorySQL;
            _unitOfWork = unitOfWork;
            _mapper = mapper;
        }

        public async Task Handle(CreateCategoryCommand request, CancellationToken cancellationToken)
        {
            var category = _mapper.Map<Domain.Entities.Category>(request);
            await _writeRepositorySQL.AddAsync(category);
            await _unitOfWork.SaveChangesAsync();   
        }
    }
}
