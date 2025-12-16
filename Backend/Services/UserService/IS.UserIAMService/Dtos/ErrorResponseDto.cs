using System.Text.Json.Serialization;

namespace IS.UserIAMService.Dtos
{
    public class ErrorResponseDto
    {
        [JsonPropertyName("error")]
        public string Error { get; set; } = default!;

        [JsonPropertyName("error_description")]
        public string ErrorDescription { get; set; } = default!;
    }

    public class BadRequestErrorResponseDto
    {
        [JsonPropertyName("error")]
        public string Filed { get; set; } = default!;

        [JsonPropertyName("error_message")]
        public string ErrorMessage { get; set; } = default!;
    }
}
