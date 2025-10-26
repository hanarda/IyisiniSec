using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Commands
{
    public class UpdateCategoryCommand : IRequest
    {
        public string Id { get; set; }
        public string CategoryName { get; set; }
        public string? ParentId { get; set; }
        public string? ImageUrl { get; set; }
    }
}
