using IS.UserIAMService.Entities;

namespace IS.UserIAMService.Dtos
{
    // FavoriteProduct DTOs
    public record FavoriteProductDto(string Id, string UserId, string ProductId, DateTime CreatedAt);
    public record CreateFavoriteProductDto(string UserId, string ProductId);

    // DietaryPreference DTOs
    public record DietaryPreferenceDto(string Id, string Name, string? Description, DietaryPreferenceType Type);
    public record CreateDietaryPreferenceDto(string Name, string? Description, DietaryPreferenceType Type);
    public record UpdateDietaryPreferenceDto(string Name, string? Description, DietaryPreferenceType Type);

    // UserDietaryPreference DTOs
    public record UserDietaryPreferenceDto(string DietaryPreferenceId, string Name, string? Description, DietaryPreferenceType Type);

    public record CreateUserDietaryPreferenceDto(string UserId, string DietaryPreferenceId);
}
