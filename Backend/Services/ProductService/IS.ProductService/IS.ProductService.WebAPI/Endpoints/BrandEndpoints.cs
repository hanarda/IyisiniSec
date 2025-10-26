namespace IS.ProductService.WebAPI.Endpoints
{
    public static class BrandEndpoints
    {
        public static void MapBrandEndpoints(this IEndpointRouteBuilder app)
        {
            var brandGroup = app.MapGroup("/brands");
            brandGroup.MapGet("/", () => "Get all brands");
            brandGroup.MapGet("/{id}", (int id) => $"Get brand with ID {id}");
            brandGroup.MapPost("/", () => "Create a new brand");
            brandGroup.MapPut("/{id}", (int id) => $"Update brand with ID {id}");
            brandGroup.MapDelete("/{id}", (int id) => $"Delete brand with ID {id}");
        }
    }
}
