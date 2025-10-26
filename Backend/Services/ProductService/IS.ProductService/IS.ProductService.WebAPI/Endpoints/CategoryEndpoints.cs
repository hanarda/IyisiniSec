namespace IS.ProductService.WebAPI.Endpoints
{
    public static class CategoryEndpoints
    {
        public static void MapCategoryEndpoints(this IEndpointRouteBuilder app)
        {
            var categoryGroup = app.MapGroup("/categories");
            categoryGroup.MapGet("/", () => "Get all categories");
            categoryGroup.MapGet("/{id}", (int id) => $"Get category with ID {id}");
            categoryGroup.MapPost("/", () => "Create a new category");
            categoryGroup.MapPut("/{id}", (int id) => $"Update category with ID {id}");
            categoryGroup.MapDelete("/{id}", (int id) => $"Delete category with ID {id}");
        }
    }
}
