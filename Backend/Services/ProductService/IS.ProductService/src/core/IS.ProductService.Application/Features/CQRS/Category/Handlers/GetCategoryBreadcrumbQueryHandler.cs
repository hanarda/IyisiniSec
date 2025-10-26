using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Category.Queries;
using IS.ProductService.Application.Features.CQRS.Category.Results;
using IS.ProductService.Application.IRepositories.SQL.Specifics;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Handlers
{
    public class GetCategoryBreadcrumbQueryHandler : IRequestHandler<GetCategoryBreadcrumbQuery, List<GetCategoryBreadcrumbQueryResult>>
    {
        private readonly ICategoryRepository _categoryRepository;
        private readonly IMapper _mapper;

        public GetCategoryBreadcrumbQueryHandler(ICategoryRepository categoryRepository, IMapper mapper)
        {
            _categoryRepository = categoryRepository;
            _mapper = mapper;
        }

        public async Task<List<GetCategoryBreadcrumbQueryResult>> Handle(GetCategoryBreadcrumbQuery request, CancellationToken cancellationToken)
        {
            var categories = await _categoryRepository.GetCategoryBreadcrumbAsync(request.LeafCategoryId);

            return _mapper.Map<List<GetCategoryBreadcrumbQueryResult>>(categories);
        }
    }
}
