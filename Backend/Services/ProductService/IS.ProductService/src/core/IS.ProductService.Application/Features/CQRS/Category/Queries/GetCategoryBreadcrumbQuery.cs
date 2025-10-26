using IS.ProductService.Application.Features.CQRS.Category.Results;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Queries
{
    public class GetCategoryBreadcrumbQuery : IRequest<List<GetCategoryBreadcrumbQueryResult>>
    {
        public GetCategoryBreadcrumbQuery(string leafCategoryId)
        {
            LeafCategoryId = leafCategoryId;
        }

        public string LeafCategoryId { get; set; }
    }
}
