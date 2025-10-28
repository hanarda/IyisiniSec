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
    public class GetAllNutritionFactsForAnalyzeQueryHandler : IRequestHandler<GetAllNutritionFactsForAnalyzeQuery, List<GetAllNutritionFactsForAnalyzeQueryResult>>
    {
        private readonly IReadRepositoryNoSQL<ProductNutritionFacts> _readRepositoryNoSQL;
        private readonly IMapper _mapper;

        public GetAllNutritionFactsForAnalyzeQueryHandler(IReadRepositoryNoSQL<ProductNutritionFacts> readRepositoryNoSQL, IMapper mapper)
        {
            _readRepositoryNoSQL = readRepositoryNoSQL;
            _mapper = mapper;
        }

        public async Task<List<GetAllNutritionFactsForAnalyzeQueryResult>> Handle(GetAllNutritionFactsForAnalyzeQuery request, CancellationToken cancellationToken)
        {
            var nutritionFactsList = await _readRepositoryNoSQL.GetByIdsAsync(request.ProductIds);
            return _mapper.Map<List<GetAllNutritionFactsForAnalyzeQueryResult>>(nutritionFactsList);
        }
    }
}
