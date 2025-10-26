using IS.ProductService.Application.Features.CQRS.Category.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Queries
{
    public class GetAllParentCategoriesQuery : IRequest<List<GetAllParentCategoriesQueryResult>>
    {
        public int CurrentPage { get; set; }
        public int Size { get; set; }   
    }
}
