using System.Text.Json.Serialization;

namespace IS.UserIAMService.Dtos
{
    public class KeycloakRegisterUserDto
    {
        [JsonPropertyName("username")]
        public string Username { get; set; } = default!;

        [JsonPropertyName("firstName")]
        public string FirstName { get; set; } = default!;

        [JsonPropertyName("lastName")]
        public string LastName { get; set; } = default!;

        [JsonPropertyName("email")]
        public string Email { get; set; } = default!;

        [JsonPropertyName("enabled")]
        public bool Enabled { get; set; } = true;

        [JsonPropertyName("emailVerified")]
        public bool EmailVerified { get; set; } = false;

        [JsonPropertyName("credentials")]
        public List<KeycloakCredential> Credentials { get; set; } = new();
    }

    public class KeycloakCredential
    {
        [JsonPropertyName("type")]
        public string Type { get; set; } = "password";

        [JsonPropertyName("temporary")]
        public bool Temporary { get; set; } = false;

        [JsonPropertyName("value")]
        public string Value { get; set; } = default!;
    }
}
