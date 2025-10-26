using IS.ProductService.Application.Features.CQRS.Brand.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Brand.Queries
{
    public class GetAllBrandsQuery : IRequest<List<GetAllBrandsQueryResult>>
    {
        public int CurrentPage { get; set; }
        public int Size { get; set; }
    }
}
