using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.Category.Commands
{
    public class DeleteCategoryCommand : IRequest
    {
        public DeleteCategoryCommand(string ıd)
        {
            Id = ıd;
        }
        public  string Id { get; set; }
    }
}
