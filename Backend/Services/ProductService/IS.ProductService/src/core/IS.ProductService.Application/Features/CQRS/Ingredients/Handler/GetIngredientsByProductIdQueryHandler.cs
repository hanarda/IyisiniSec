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
    public class GetIngredientsByProductIdQueryHandler : IRequestHandler<GetIngredientsByProductIdQuery, GetIngredientsByProductIdQueryResult>
    {
        private readonly IReadRepositoryNoSQL<ProductIngredients> _readRepository;
        private readonly IMapper _mapper;

        public GetIngredientsByProductIdQueryHandler(IReadRepositoryNoSQL<ProductIngredients> readRepository, IMapper mapper)
        {
            _readRepository = readRepository;
            _mapper = mapper;
        }

        public async Task<GetIngredientsByProductIdQueryResult> Handle(GetIngredientsByProductIdQuery request, CancellationToken cancellationToken)
        {
            var ingredients = await _readRepository.GetAsync(x => x.ProductId == request.ProductId);

            return _mapper.Map<GetIngredientsByProductIdQueryResult>(ingredients);
        }
    }
}
