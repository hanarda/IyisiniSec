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
    public class GetAllParentCategoriesQueryHandler : IRequestHandler<GetAllParentCategoriesQuery, List<GetAllParentCategoriesQueryResult>>
    {
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Category> readRepository;
        private readonly IMapper _mapper;

        public GetAllParentCategoriesQueryHandler(IReadRepositorySQL<Domain.Entities.Category> readRepository, IMapper mapper)
        {
            this.readRepository = readRepository;
            _mapper = mapper;
        }

        public async Task<List<GetAllParentCategoriesQueryResult>> Handle(GetAllParentCategoriesQuery request, CancellationToken cancellationToken)
        {
            var queryable = readRepository.Table;

            var parentCategoriesQuery = queryable.Where(c => c.ParentId == null);
            var parentCategories = await parentCategoriesQuery.ToListAsync(cancellationToken);

            var result = _mapper.Map<List<GetAllParentCategoriesQueryResult>>(parentCategories);

            return result;
        }
    }
}
