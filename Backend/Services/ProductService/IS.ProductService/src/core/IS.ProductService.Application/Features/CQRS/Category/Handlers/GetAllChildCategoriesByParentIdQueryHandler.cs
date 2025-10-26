using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Category.Queries;
using IS.ProductService.Application.Features.CQRS.Category.Results;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Handlers
{
    public class GetAllChildCategoriesByParentIdQueryHandler : IRequestHandler<GetAllChildCategoriesByParentIdQuery, List<GetAllChildCategoriesByParentIdQueryResult>>
    {
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Category> _readRepository;
        private readonly IMapper _mapper;

        public GetAllChildCategoriesByParentIdQueryHandler(IReadRepositorySQL<Domain.Entities.Category> readRepository, IMapper mapper)
        {
            _readRepository = readRepository;
            _mapper = mapper;
        }

        public async Task<List<GetAllChildCategoriesByParentIdQueryResult>> Handle(GetAllChildCategoriesByParentIdQuery request, CancellationToken cancellationToken)
        {
            var queryable = _readRepository.Table;

            var childCategoriesQuery = queryable.Where(c => c.ParentId == request.ParentId);
            var childCategories = await childCategoriesQuery.ToListAsync();

            return _mapper.Map<List<GetAllChildCategoriesByParentIdQueryResult>>(childCategories);
             
        }
    }
}
