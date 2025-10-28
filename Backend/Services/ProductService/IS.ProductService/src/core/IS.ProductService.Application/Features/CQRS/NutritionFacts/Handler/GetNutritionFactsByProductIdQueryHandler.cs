using AutoMapper;
using IS.ProductService.Application.Features.CQRS.NutritionFacts.Queries;
using IS.ProductService.Application.Features.CQRS.NutritionFacts.Results;
using IS.ProductService.Application.IRepositories.NoSQL;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.NutritionFacts.Handler
{
    public class GetNutritionFactsByProductIdQueryHandler : IRequestHandler<GetNutritionFactsByProductIdQuery, GetNutritionFactsByProductIdQueryResult>
    {
        private readonly IReadRepositoryNoSQL<ProductNutritionFacts> _readRepositoryNoSQL;
        private readonly IMapper _mapper;

        public GetNutritionFactsByProductIdQueryHandler(IReadRepositoryNoSQL<ProductNutritionFacts> readRepositoryNoSQL, IMapper mapper)
        {
            _readRepositoryNoSQL = readRepositoryNoSQL;
            _mapper = mapper;
        }

        public async Task<GetNutritionFactsByProductIdQueryResult> Handle(GetNutritionFactsByProductIdQuery request, CancellationToken cancellationToken)
        {
            var nutritionFacts =  await _readRepositoryNoSQL.GetAsync(x => x.ProductId == request.ProductId);
            var result = _mapper.Map<GetNutritionFactsByProductIdQueryResult>(nutritionFacts);
            return result;
        }
    }
}
