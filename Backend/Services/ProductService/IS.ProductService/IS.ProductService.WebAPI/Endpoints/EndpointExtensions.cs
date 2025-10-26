namespace IS.ProductService.WebAPI.Endpoints
{
    public static class EndpointExtensions
    {
        public static void MapApiEndpoints(this IEndpointRouteBuilder app)
        {
            var apiGroup = app.MapGroup("/api");

            apiGroup.MapProductEndpoints();
            apiGroup.MapBrandEndpoints();
            apiGroup.MapCategoryEndpoints();
        }
    }
}
