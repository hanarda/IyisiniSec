using IS.ProductService.Application.Features.CQRS.Category.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Queries
{
    public class GetAllChildCategoriesByParentIdQuery : IRequest<List<GetAllChildCategoriesByParentIdQueryResult>>
    {
        public GetAllChildCategoriesByParentIdQuery(string parentId)
        {
            ParentId = parentId;
        }

        public string ParentId { get; set; }
    }
}
