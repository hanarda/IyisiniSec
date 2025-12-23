using Amazon.Runtime.Internal;
using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.Features.CQRS.Product.Commands;
using IS.ProductService.Application.Features.CQRS.Product.Queries;
using IS.ProductService.Application.Features.CQRS.ProductImages.Commands;
using IS.ProductService.Application.Features.CQRS.ProductVariants.Commands;
using IS.ProductService.Application.Features.CQRS.ProductVariants.Queries;
using MediatR;
using Microsoft.AspNetCore.Mvc;
using System.Text.Json;

namespace IS.ProductService.WebAPI.Endpoints
{
    public static class ProductEndpoints
    {
        public static void MapProductEndpoints(this IEndpointRouteBuilder app)
        {
            var productGroup = app.MapGroup("/products");

            productGroup.MapPost("/admin", async ([FromForm] CreateProductDto dto, IMediator mediator, IImageService imageService) =>
            {
                var uploadedImageDtos = new List<CreateProductImageDto>();

                if (dto.Images != null && dto.Images.Count > 0)
                {
                    int order = 1;
                    foreach (var file in dto.Images)
                    {
                        string imageUrl = await imageService.UploadAsync(file,"products");

                        uploadedImageDtos.Add(new CreateProductImageDto
                        {
                            ImageUrl = imageUrl,
                            Order = order++
                        });
                    }
                }

                var command = new CreateAdminProductCommand
                {
                    ProductName = dto.ProductName,
                    BrandId = dto.BrandId,
                    CategoryId = dto.CategoryId,
                    IsFinal = dto.IsFinal,

                    Ingredients = dto.Ingredients,
                    NutritionFacts = dto.NutritionFacts,

                    ProductImages = uploadedImageDtos
                };

                await mediator.Send(command);

                return Results.Ok();
            }).DisableAntiforgery();

            productGroup.MapPost("/csv", async (IFormFile file, IMediator mediator) =>
            {
                if (file == null || file.Length == 0)
                    return Results.BadRequest("No file uploaded.");

                var tempFilePath = Path.GetTempFileName();
                using (var stream = File.Create(tempFilePath))
                {
                    await file.CopyToAsync(stream);
                }

                var command = new CreateProductsWithCSVCommand { FilePath = tempFilePath };
                await mediator.Send(command);
                return Results.Ok("File uploaded and processing started.");
            }).DisableAntiforgery();

            productGroup.MapGet("/", async ([AsParameters] GetAllProductsQuery query, IMediator mediator) =>
            {
                var result = await mediator.Send(query);
                return Results.Ok(result);
            });

            productGroup.MapGet("/{id}/details", async (string id, IMediator mediator) =>
            {
                var result = await mediator.Send(new GetProductDetailsQuery(id));
                return result != null ? Results.Ok(result) : Results.NotFound();
            });

            productGroup.MapGet("/{id}/ingredients-nutritions", async (string id, IMediator mediator) =>
            {
                var result = await mediator.Send(new GetProductIngredientsAndNutritionQuery(id));
                return Results.Ok(result);
            });

            productGroup.MapGet("/barcode/{barcode}", async (string barcode, IMediator mediator) =>
            {
                var productId = await mediator.Send(new GetProductByBarcodeQuery(barcode));
                if (productId == null)
                    return Results.NotFound();

                var product = await mediator.Send(new GetProductDetailsQuery(productId));
                return product != null ? Results.Ok(product) : Results.NotFound();
            });

            productGroup.MapGet("/category/{categoryId}", async (string categoryId, IMediator mediator) =>
            {
                var result = await mediator.Send(new GetProductsByRecursiveCategoryIdQuery(categoryId));
                return Results.Ok(result);
            });

            productGroup.MapGet("/pending", async ([AsParameters] GetPendingProductsQuery query, IMediator mediator) =>
            {
                var result = await mediator.Send(query);
                return Results.Ok(result);
            });

            productGroup.MapGet("/count", async (IMediator mediator) =>
            {
                var result = await mediator.Send(new GetProductCountQuery());
                return Results.Ok(result);
            });

            productGroup.MapGet("/pending-count", async (IMediator mediator) =>
            {
                var result = await mediator.Send(new GetPendingProductCountQuery());
                return Results.Ok(result);
            });

            productGroup.MapPost("/{id}/images", async (string id, IFormFile file, IMediator mediator) =>
            {
                if (file == null || file.Length == 0)
                    return Results.BadRequest("No file uploaded.");

                var command = new UploadProductImageCommand { ProductId = id, Image = file };
                await mediator.Send(command);
                return Results.Ok();
            }).DisableAntiforgery();

            productGroup.MapPost("/add-barcode", async ([FromBody] CreateProductVariantCommand command, IMediator mediator) =>
            {
                await mediator.Send(command);
                return Results.Ok();
            }).DisableAntiforgery();

            productGroup.MapGet("/list-barcode", async (string id, IMediator mediator) =>
            {
                var list = await mediator.Send(new GetVariantsByProductIdQuery(id));
                return Results.Ok(list);
            });

            productGroup.MapPost("/favorites", async ([FromBody] List<string> productIds, IMediator mediator) =>
            {
                var result = await mediator.Send(new GetUserFavoriteProductsQuery(productIds));
                return Results.Ok(result);
            });

            productGroup.MapPut("/{id}/approve", async (string id, IMediator mediator) =>
            {
                await mediator.Send(new ApproveProductCommand(id));
                return Results.Ok();
            });

            productGroup.MapDelete("/{id}", async (string id, IMediator mediator) =>
            {
                await mediator.Send(new DeleteProductCommand(id));
                return Results.NoContent();
            });

        }
    }
}
