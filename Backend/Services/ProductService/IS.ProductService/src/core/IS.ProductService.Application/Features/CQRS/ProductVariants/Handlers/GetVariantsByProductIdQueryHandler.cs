using AutoMapper;
using IS.ProductService.Application.Features.CQRS.ProductVariants.Queries;
using IS.ProductService.Application.Features.CQRS.ProductVariants.Results;
using IS.ProductService.Application.IRepositories.SQL;
using MediatR;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.ProductVariants.Handlers
{
    public class GetVariantsByProductIdQueryHandler : IRequestHandler<GetVariantsByProductIdQuery, List<GetVariantsByProductIdQueryResult>?>
    {
        private readonly IReadRepositorySQL<Domain.Entities.ProductVariants> _variantReadRepositorySQL;
        private readonly IMapper _mapper;

        public GetVariantsByProductIdQueryHandler(IReadRepositorySQL<Domain.Entities.ProductVariants> variantReadRepositorySQL, IMapper mapper)
        {
            _variantReadRepositorySQL = variantReadRepositorySQL;
            _mapper = mapper;
        }

        public async Task<List<GetVariantsByProductIdQueryResult>?> Handle(GetVariantsByProductIdQuery request, CancellationToken cancellationToken)
        {
            var variant = await _variantReadRepositorySQL.Table
                .Where(v => v.ProductId == request.ProductId)
                .ToListAsync();

            if (variant == null || !variant.Any())
                return null;

            return _mapper.Map<List<GetVariantsByProductIdQueryResult>>(variant);
        }
    }
}
