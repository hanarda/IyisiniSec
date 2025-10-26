using AutoMapper;
using IS.ProductService.Application.Features.CQRS.Brand.Commands;
using IS.ProductService.Application.Features.CQRS.Brand.Results;
using IS.ProductService.Application.Features.CQRS.Category.Commands;
using IS.ProductService.Application.Features.CQRS.Category.Results;
using IS.ProductService.Application.Features.CQRS.Product.Results;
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
            CreateMap<Brand, CreateBrandCommand>().ReverseMap();
            CreateMap<Brand, GetAllBrandsQueryResult>().ReverseMap();

            CreateMap<Category, CreateCategoryCommand>().ReverseMap();
            CreateMap<Category, UpdateCategoryCommand>().ReverseMap();
            CreateMap<Category, GetAllChildCategoriesByParentIdQueryResult>().ReverseMap();
            CreateMap<Category, GetCategoryBreadcrumbQueryResult>().ReverseMap();
            CreateMap<Category, GetAllParentCategoriesQueryResult>().ReverseMap();

            CreateMap<Product, GetProductByBarcodeQueryResult>().ReverseMap();
            CreateMap<Product, GetProductsByRecursiveCategoryIdQueryResult>().ReverseMap();
        }
    }
}
