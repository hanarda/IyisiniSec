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
    public class GetAllCategoriesWithoutPagingQueryHandler: IRequestHandler<GetAllCategoriesWithoutPagingQuery, List<GetAllCategoriesWithoutPagingQueryResult>>
    {
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Category> readRepository;
        private readonly IMapper _mapper;

        public GetAllCategoriesWithoutPagingQueryHandler(
            IReadRepositorySQL<IS.ProductService.Domain.Entities.Category> readRepository,
            IMapper mapper)
        {
            this.readRepository = readRepository;
            _mapper = mapper;
        }

        public async Task<List<GetAllCategoriesWithoutPagingQueryResult>> Handle(GetAllCategoriesWithoutPagingQuery request, CancellationToken cancellationToken)
        {
            var allCategories = await readRepository.Table
                                                    .ToListAsync(cancellationToken);

            var result = _mapper.Map<List<GetAllCategoriesWithoutPagingQueryResult>>(allCategories);

            return result;
        }
    }
}

