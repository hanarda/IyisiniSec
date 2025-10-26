using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Category.Commands;
using IS.ProductService.Application.IRepositories;
using IS.ProductService.Application.IRepositories.Postgre;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Handlers
{
    public class UpdateCategoryCommandHandler : IRequestHandler<UpdateCategoryCommand>
    {
        private readonly IWriteRepositorySQL<IS.ProductService.Domain.Entities.Category> _writeRepositorySQL;
        private readonly IUnitOfWork _unitOfWork;
        private readonly IMapper _mapper;

        public UpdateCategoryCommandHandler(IWriteRepositorySQL<Domain.Entities.Category> writeRepositorySQL, IUnitOfWork unitOfWork, IMapper mapper)
        {
            _writeRepositorySQL = writeRepositorySQL;
            _unitOfWork = unitOfWork;
            _mapper = mapper;
        }

        public async Task Handle(UpdateCategoryCommand request, CancellationToken cancellationToken)
        {
            var category = _mapper.Map<Domain.Entities.Category>(request);
            _writeRepositorySQL.Update(category);
            await _unitOfWork.SaveChangesAsync();
        }
    }
}
