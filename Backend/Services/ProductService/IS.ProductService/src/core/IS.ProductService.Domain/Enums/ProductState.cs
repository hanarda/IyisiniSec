using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Domain.Enums
{
    public enum ProductState
    {
        Draft = 0,
        AwaitingApproval = 1,
        Active = 2,
        Archived = 3,
        Rejected = 4
    }
}
