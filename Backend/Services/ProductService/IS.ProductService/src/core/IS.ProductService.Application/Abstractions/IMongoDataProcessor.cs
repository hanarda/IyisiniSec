using IS.ProductService.Application.Dtos;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Abstractions
{
    public interface IMongoDataProcessor
    {
        Task ProcessMongoData(string productId,
                                CreateProductIngredientsDto ingredientsDto,
                                CreateProductNutritionFactsDto nutritionFactsDto);
    }
}
