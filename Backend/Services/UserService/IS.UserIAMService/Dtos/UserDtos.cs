using System.Text.Json.Serialization;

namespace IS.UserIAMService.Dtos
{
    // Keycloak'tan dönen user bilgisi
    public class KeycloakUserDto
    {
        [JsonPropertyName("id")]
        public string Id { get; set; } = default!;

        [JsonPropertyName("username")]
        public string Username { get; set; } = default!;

        [JsonPropertyName("firstName")]
        public string? FirstName { get; set; }

        [JsonPropertyName("lastName")]
        public string? LastName { get; set; }

        [JsonPropertyName("email")]
        public string? Email { get; set; }

        [JsonPropertyName("enabled")]
        public bool Enabled { get; set; }

        [JsonPropertyName("emailVerified")]
        public bool EmailVerified { get; set; }

        [JsonPropertyName("createdTimestamp")]
        public long CreatedTimestamp { get; set; }

        public DateTime CreatedDate => DateTimeOffset.FromUnixTimeMilliseconds(CreatedTimestamp).DateTime;
    }


    // User güncelleme için DTO
    public record UpdateUserDto(
        string? FirstName,
        string? LastName,
        string? Email,
        bool? Enabled,
        bool? EmailVerified);

    // Şifre güncelleme için DTO
    public record UpdatePasswordDto(string NewPassword, bool Temporary = false);

    // Google Sync için DTO
    public record SyncUserDto(List<string>? DietaryPreferenceIds);

    // Yeni kullanıcı oluşturma için DTO
    public record CreateUserDto(
        string Username,
        string Email,
        string FirstName,
        string LastName);

    public record UserDto(
        string Id,
        string Username,
        string Email,
        string FirstName,
        string LastName);

    public record UserProfileDto(
        string Id,
        string Username,
        string Email,
        string FirstName,
        string LastName,
        DateTime CreatedAt,
        List<UserDietaryPreferenceDto> DietaryPreferences);
}

