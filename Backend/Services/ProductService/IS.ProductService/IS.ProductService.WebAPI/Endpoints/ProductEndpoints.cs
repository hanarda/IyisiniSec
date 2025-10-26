namespace IS.ProductService.WebAPI.Endpoints
{
    public static class ProductEndpoints
    {
        public static void MapProductEndpoints(this IEndpointRouteBuilder app)
        {
            var productGroup = app.MapGroup("/products");

            productGroup.MapGet("/", () => "Get all products");
            productGroup.MapGet("/{id}", (int id) => $"Get product with ID {id}");
            productGroup.MapPost("/", () => "Create a new product");
            productGroup.MapPut("/{id}", (int id) => $"Update product with ID {id}");
            productGroup.MapDelete("/{id}", (int id) => $"Delete product with ID {id}");
        }
    }
}
