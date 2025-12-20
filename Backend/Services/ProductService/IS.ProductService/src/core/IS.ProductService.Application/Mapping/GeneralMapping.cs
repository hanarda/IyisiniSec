using AutoMapper;
using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.Features.CQRS.Brand.Commands;
using IS.ProductService.Application.Features.CQRS.Brand.Results;
using IS.ProductService.Application.Features.CQRS.Category.Commands;
using IS.ProductService.Application.Features.CQRS.Category.Results;
using IS.ProductService.Application.Features.CQRS.Ingredients.Command;
using IS.ProductService.Application.Features.CQRS.NutritionFacts.Command;
using IS.ProductService.Application.Features.CQRS.Product.Commands;
using IS.ProductService.Application.Features.CQRS.Product.Results;
using IS.ProductService.Application.Features.CQRS.ProductVariants.Commands;
using IS.ProductService.Application.Features.CQRS.ProductVariants.Results;
using IS.ProductService.Domain.Entities;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Mapping
{
    public class GeneralMapping : Profile
    {
        public GeneralMapping()
        {
            CreateMap<Brand, GetAllBrandsQueryResult>().ReverseMap();

            CreateMap<Category, CreateCategoryCommand>().ReverseMap();
            CreateMap<Category, UpdateCategoryCommand>().ReverseMap();
            CreateMap<Category, GetAllChildCategoriesByParentIdQueryResult>().ReverseMap();
            CreateMap<Category, GetCategoryBreadcrumbQueryResult>().ReverseMap();
            CreateMap<Category, GetAllParentCategoriesQueryResult>().ReverseMap();
            CreateMap<Category, GetAllCategoriesWithoutPagingQueryResult>().ReverseMap();

            CreateMap<Product, GetProductByBarcodeQueryResult>().ReverseMap();
            CreateMap<Product, GetProductsByRecursiveCategoryIdQueryResult>()
                .ForMember(dest => dest.PrimaryImageUrl, opt => opt.MapFrom(src => src.ProductImages != null && src.ProductImages.Any() ? src.ProductImages.OrderBy(x => x.Order).FirstOrDefault().ImageUrl : null))
                .ReverseMap();
            CreateMap<Product, CreateAdminProductCommand>().ReverseMap();

            CreateMap<ProductIngredients, CreateProductIngredientsCommand>().ReverseMap();
            CreateMap<ProductIngredients, UpdateProductIngredientsCommand>().ReverseMap();
            CreateMap<ProductIngredients, CreateProductIngredientsDto>().ReverseMap();

            CreateMap<ProductNutritionFacts, CreateProductNutritionFactsCommand>().ReverseMap();
            CreateMap<ProductNutritionFacts, UpdateProductNutritionFactsCommand>().ReverseMap();
            CreateMap<ProductNutritionFacts, CreateProductNutritionFactsDto>().ReverseMap();

            CreateMap<ProductImage, CreateProductImageDto>().ReverseMap();

            CreateMap<Ingredient, IngredientDto>().ReverseMap();

            CreateMap<ProductVariants, CreateProductVariantCommand>().ReverseMap();
            CreateMap<ProductVariants, GetVariantsByProductIdQueryResult>().ReverseMap();

        }
    }
}
