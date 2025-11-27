using IS.ProductService.Application.Features.CQRS.Brand.Commands;
using IS.ProductService.Application.Features.CQRS.Brand.Queries;
using MediatR;
using Microsoft.AspNetCore.Components.Forms;

namespace IS.ProductService.WebAPI.Endpoints
{
    public static class BrandEndpoints
    {
        public static void MapBrandEndpoints(this IEndpointRouteBuilder app)
        {
            var brandGroup = app.MapGroup("/brands");


            brandGroup.MapGet("/", async (IMediator _mediator, int currentPage = 1, int size = 10) => 
            {
                var query = new GetAllBrandsQuery
                {
                    CurrentPage = currentPage,
                    Size = size
                };

                var brands = await _mediator.Send(query);

                return Results.Ok(brands);
            });

            brandGroup.MapPost("/", async (CreateBrandCommand command, IMediator _mediator) => 
            {
                await _mediator.Send(command);

                return Results.Ok();
            });

            brandGroup.MapDelete("/{id}", async (string id , IMediator _mediator )=> 
            {
                await _mediator.Send(new DeleteBrandCommand(id));

                return Results.NoContent();
            });
        }
    }
}
