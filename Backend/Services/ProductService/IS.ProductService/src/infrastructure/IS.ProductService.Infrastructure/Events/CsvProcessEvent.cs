using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Infrastructure.Events
{
    public class CsvProcessedEvent
    {
        public bool IsSuccess { get; set; }
        public string Message { get; set; }
    }
}
