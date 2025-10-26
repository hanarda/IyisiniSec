using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Application.IRepositories.SQL.Specifics;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Product.Handlers
{
    public class GetProductsByRecursiveCategoryIdQueryHandler : IRequestHandler<GetProductsByRecursiveCategoryIdQuery, List<GetProductsByRecursiveCategoryIdQueryResult>>
    {
        private readonly IProductRepository _repository;
        private readonly IMapper _mapper;

        public GetProductsByRecursiveCategoryIdQueryHandler(IProductRepository repository, IMapper mapper)
        {
            _repository = repository;
            _mapper = mapper;
        }

        public async Task<List<GetProductsByRecursiveCategoryIdQueryResult>> Handle(GetProductsByRecursiveCategoryIdQuery request, CancellationToken cancellationToken)
        {
            var products = await _repository.GetProductsByRecursiveCategoryIdAsync(request.CategoryId);

            return _mapper.Map<List<GetProductsByRecursiveCategoryIdQueryResult>>(products);
        }
    }
}
