using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Ingredients.Queries;
using IS.ProductService.Application.Features.CQRS.Ingredients.Results;
using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Ingredients.Handler
{
    public class GetAllIngredientsForAnalyzeQueryHandler : IRequestHandler<GetAllIngredientsForAnalyzeQuery, List<GetAllIngredientsForAnalyzeQueryResult>>
    {
        private readonly IReadRepositoryNoSQL<ProductIngredients> _readRepository;
        private readonly IMapper _mapper;

        public GetAllIngredientsForAnalyzeQueryHandler(IReadRepositoryNoSQL<ProductIngredients> readRepository, IMapper mapper)
        {
            _readRepository = readRepository;
            _mapper = mapper;
        }

        public async Task<List<GetAllIngredientsForAnalyzeQueryResult>> Handle(GetAllIngredientsForAnalyzeQuery request, CancellationToken cancellationToken)
        {
            var ingredientsList = await _readRepository.GetByIdsAsync(request.ProductIds);
            return _mapper.Map<List<GetAllIngredientsForAnalyzeQueryResult>>(ingredientsList);
        }
    }
}
