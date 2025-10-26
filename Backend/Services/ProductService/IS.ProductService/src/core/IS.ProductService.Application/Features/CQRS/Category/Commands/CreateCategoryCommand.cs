using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Commands
{
    public class CreateCategoryCommand : IRequest
    {
        public string CategoryName { get; set; }
        public string? ParentId { get; set; }
        public string? ImageUrl { get; set; }
    }
}
