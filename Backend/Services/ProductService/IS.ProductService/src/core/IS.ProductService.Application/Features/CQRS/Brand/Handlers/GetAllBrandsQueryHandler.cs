using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Brand.Queries;
using IS.ProductService.Application.Features.CQRS.Brand.Results;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using Microsoft.EntityFrameworkCore;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Brand.Handlers
{
    public class GetAllBrandsQueryHandler : IRequestHandler<GetAllBrandsQuery, List<GetAllBrandsQueryResult>>
    {
        private readonly IMapper _mapper;
        private readonly IReadRepositorySQL<IS.ProductService.Domain.Entities.Brand> _readRepository;

        public GetAllBrandsQueryHandler(IMapper mapper, IReadRepositorySQL<Domain.Entities.Brand> readRepository)
        {
            _mapper = mapper;
            _readRepository = readRepository;
        }

        public async Task<List<GetAllBrandsQueryResult>> Handle(GetAllBrandsQuery request, CancellationToken cancellationToken)
        {
            var queryable = _readRepository.Table;

            var totalCount = await queryable.CountAsync(cancellationToken);

            var brands = await queryable
                .Skip((request.CurrentPage - 1) * request.Size)
                .Take(request.Size)
                .ToListAsync(cancellationToken);

            return _mapper.Map<List<GetAllBrandsQueryResult>>(brands);
        }
    }
}
