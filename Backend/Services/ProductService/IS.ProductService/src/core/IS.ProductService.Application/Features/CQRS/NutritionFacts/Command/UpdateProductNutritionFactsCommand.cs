using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.NutritionFacts.Command
{
    public class UpdateProductNutritionFactsCommand : IRequest
    {
        public string Id { get; set; }
        public DateTime LastUpdatedAt { get; set; } = DateTime.UtcNow;
        public string ProductId { get; set; }
        public string ServingSize { get; set; }
        public bool PerPortion { get; set; }
        public double Calories { get; set; }
        public double Fat { get; set; }
        public double SaturatedFat { get; set; }
        public double TransFat { get; set; }
        public double Carbohydrate { get; set; }
        public double Sugars { get; set; }
        public double Fibre { get; set; }
        public double Protein { get; set; }
        public Dictionary<string, object> ExtraFields { get; set; } = new Dictionary<string, object>();
    }
}
