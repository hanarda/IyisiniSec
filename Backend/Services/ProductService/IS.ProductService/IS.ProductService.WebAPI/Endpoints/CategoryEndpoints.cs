using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.Dtos;
using IS.ProductService.Application.Features.CQRS.Category.Commands;
using IS.ProductService.Application.Features.CQRS.Category.Queries;
using MediatR;
using Microsoft.AspNetCore.Mvc;

namespace IS.ProductService.WebAPI.Endpoints
{
    public static class CategoryEndpoints
    {
        public static void MapCategoryEndpoints(this IEndpointRouteBuilder app)
        {
            var categoryGroup = app.MapGroup("/categories");

            categoryGroup.MapGet("/main-categories", async (IMediator mediator, [AsParameters] GetAllParentCategoriesQuery query) =>
            {
                var result = await mediator.Send(query);
                return Results.Ok(result);
            });

            categoryGroup.MapGet("/count", async (IMediator mediator) =>
            {
                var result = await mediator.Send(new GetCategoryCountQuery());
                return Results.Ok(result);
            });

            categoryGroup.MapGet("/all", async (IMediator mediator) =>
            {
                var query = new GetAllCategoriesWithoutPagingQuery();
                var result = await mediator.Send(query);
                return Results.Ok(result);
            });

            categoryGroup.MapGet("/allparents", async (IMediator mediator) =>
            {
                var query = new GetAllParentCategoriesQuery();
                var result = await mediator.Send(query);
                return Results.Ok(result);
            });


            categoryGroup.MapGet("/{parentId}/children", async (string parentId, IMediator mediator) =>
            {
                var query = new GetAllChildCategoriesByParentIdQuery(parentId);
                var result = await mediator.Send(query);
                return Results.Ok(result);
            });

            categoryGroup.MapGet("/{leafCategoryId}/breadcrumb", async (string leafCategoryId, IMediator mediator) =>
            {
                var query = new GetCategoryBreadcrumbQuery(leafCategoryId);
                var result = await mediator.Send(query);
                return Results.Ok(result);
            });

            categoryGroup.MapPost("/", async ([FromForm] CreateCategoryDto dto, IMediator _meaditor, IImageService imageService) => {

                var imageUrl = dto.ImageFile != null
                    ? await imageService.UploadAsync(dto.ImageFile, "categories")
                    : null;

                var command = new CreateCategoryCommand {
                    CategoryName = dto.CategoryName,
                    ParentId = dto.ParentId,
                    ImageUrl = imageUrl
                };

                await _meaditor.Send(command);

                return Results.Ok();
            }).DisableAntiforgery();

            categoryGroup.MapPut("/", (UpdateCategoryCommand command, IMediator _mediator) => { 

                _mediator.Send(command);
                return Results.Ok();
            });

            categoryGroup.MapDelete("/{id}", (string id, IMediator _mediator) => { 
                var query = new DeleteCategoryCommand(id);
                _mediator.Send(query);

            });
        }
    }
}
