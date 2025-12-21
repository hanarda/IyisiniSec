using IS.UserIAMService.Dtos;
using IS.UserIAMService.Services.Interfaces;
using IS.UserIAMService.Settings;
using Microsoft.Extensions.Options;
using System.Net;
using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;

namespace IS.UserIAMService.Services
{
    public class KeycloakService(
        IOptions<KeyCloakConfiguration> options,
        IHttpClientFactory httpClientFactory) : IKeycloakService
    {
        private readonly KeyCloakConfiguration _config = options.Value;
        public string RedirectToGoogle()
        {
            var keycloakUrl = $"{_config.HostName}/realms/{_config.Realm}/protocol/openid-connect/auth" +
                      $"?client_id={_config.ClientId}" +
                      "&response_type=code" +
                      "&scope=openid profile email" +
                      "&redirect_uri=iyisinisec://callback" + // Mobil geri döneceği yer
                      "&kc_idp_hint=google";

            return keycloakUrl;
        }
        public async Task<KeycloakTokenResponse> LoginAsync(string username, string password, bool isAdminWeb = false)
        {
            using var httpClient = httpClientFactory.CreateClient();

            // Mobil için MobileClientId, AdminWeb için AdminWebClientId kullan
            var clientId = isAdminWeb ? _config.AdminWebClientId : _config.MobileClientId;

            var requestBody = new Dictionary<string, string>
            {
                { "client_id", clientId },
                { "grant_type", "password" },
                { "username", username },
                { "password", password }
            };

            // Sadece AdminWeb (confidential client) için secret ekle
            if (isAdminWeb)
            {
                requestBody.Add("client_secret", _config.AdminWebClientSecret);
            }

            var requestContent = new FormUrlEncodedContent(requestBody);
            var tokenEndpoint = $"{_config.HostName}/realms/{_config.Realm}/protocol/openid-connect/token";

            var response = await httpClient.PostAsync(tokenEndpoint, requestContent);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                if (response.StatusCode == HttpStatusCode.BadRequest)
                {
                    var errorResponse = JsonSerializer.Deserialize<BadRequestErrorResponseDto>(responseContent);
                    throw new Exception($"Login failed: {errorResponse?.Filed} - {errorResponse?.ErrorMessage}");
                }
                else if (response.StatusCode == HttpStatusCode.Unauthorized)
                {
                    var errorResponse = JsonSerializer.Deserialize<ErrorResponseDto>(responseContent);
                    throw new UnauthorizedAccessException($"Invalid credentials: {errorResponse?.ErrorDescription}");
                }
                else
                {
                    var errorResponse = JsonSerializer.Deserialize<ErrorResponseDto>(responseContent);
                    throw new Exception($"Login failed: {errorResponse?.Error} - {errorResponse?.ErrorDescription}");
                }
            }

            var tokenResponse = JsonSerializer.Deserialize<KeycloakTokenResponse>(responseContent);
            return tokenResponse ?? throw new Exception("Failed to deserialize token response");
        }
        public async Task<bool> RegisterUserAsync(RegisterDto registerDto)
        {
            var adminToken = await GetAdminAccessTokenAsync();

            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            var keycloakUser = new KeycloakRegisterUserDto
            {
                Username = registerDto.UserName,
                FirstName = registerDto.FirstName,
                LastName = registerDto.LastName,
                Email = registerDto.Email,
                Enabled = true,
                EmailVerified = false,
                Credentials = new List<KeycloakCredential>
                {
                    new KeycloakCredential
                    {
                        Type = "password",
                        Temporary = false,
                        Value = registerDto.Password
                    }
                }
            };

            var jsonContent = JsonSerializer.Serialize(keycloakUser);
            var content = new StringContent(jsonContent, Encoding.UTF8, "application/json");

            var createUserEndpoint = $"{_config.HostName}/admin/realms/{_config.Realm}/users";

            var response = await httpClient.PostAsync(createUserEndpoint, content);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                if (response.StatusCode == HttpStatusCode.Conflict)
                {
                    throw new Exception("User already exists with this username or email");
                }
                else if (response.StatusCode == HttpStatusCode.BadRequest)
                {
                    var errorResponse = JsonSerializer.Deserialize<BadRequestErrorResponseDto>(responseContent);
                    throw new Exception($"Registration failed: {errorResponse?.Filed} - {errorResponse?.ErrorMessage}");
                }
                else
                {
                    throw new Exception($"Registration failed: {response.StatusCode} - {responseContent}");
                }
            }

            return response.StatusCode == HttpStatusCode.Created;
        }
        public async Task<string> GetAdminAccessTokenAsync()
        {
            using var httpClient = httpClientFactory.CreateClient();

            var requestBody = new Dictionary<string, string>
            {
                { "client_id", _config.ClientId },
                { "client_secret", _config.ClientSecret },
                { "grant_type", "client_credentials" }
            };

            var requestContent = new FormUrlEncodedContent(requestBody);
            var tokenEndpoint = $"{_config.HostName}/realms/{_config.Realm}/protocol/openid-connect/token";

            var response = await httpClient.PostAsync(tokenEndpoint, requestContent);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                if (response.StatusCode == HttpStatusCode.BadRequest)
                {
                    var errorResponse = JsonSerializer.Deserialize<BadRequestErrorResponseDto>(responseContent);
                    throw new Exception($"Error getting admin access token: {errorResponse?.Filed} - {errorResponse?.ErrorMessage}");
                }
                else
                {
                    var errorResponse = JsonSerializer.Deserialize<ErrorResponseDto>(responseContent);
                    throw new Exception($"Error getting admin access token: {errorResponse?.Error} - {errorResponse?.ErrorDescription}");
                }
            }

            var tokenResponse = JsonSerializer.Deserialize<KeycloakTokenResponse>(responseContent);
            return tokenResponse?.AccessToken ?? string.Empty;
        }
        public async Task<KeycloakTokenResponse> RefreshTokenAsync(string refreshToken)
        {
            using var httpClient = httpClientFactory.CreateClient();

            var requestBody = new Dictionary<string, string>
            {
                { "client_id", _config.ClientId },
                { "client_secret", _config.ClientSecret },
                { "grant_type", "refresh_token" },
                { "refresh_token", refreshToken }
            };

            var requestContent = new FormUrlEncodedContent(requestBody);
            var tokenEndpoint = $"{_config.HostName}/realms/{_config.Realm}/protocol/openid-connect/token";

            var response = await httpClient.PostAsync(tokenEndpoint, requestContent);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                if (response.StatusCode == HttpStatusCode.BadRequest)
                {
                    var errorResponse = JsonSerializer.Deserialize<ErrorResponseDto>(responseContent);
                    throw new Exception($"Token refresh failed: {errorResponse?.Error} - {errorResponse?.ErrorDescription}");
                }
                else if (response.StatusCode == HttpStatusCode.Unauthorized)
                {
                    throw new UnauthorizedAccessException("Refresh token is invalid or expired");
                }
                else
                {
                    var errorResponse = JsonSerializer.Deserialize<ErrorResponseDto>(responseContent);
                    throw new Exception($"Token refresh failed: {errorResponse?.Error} - {errorResponse?.ErrorDescription}");
                }
            }

            var tokenResponse = JsonSerializer.Deserialize<KeycloakTokenResponse>(responseContent);
            return tokenResponse ?? throw new Exception("Failed to deserialize token response");
        }
        public async Task<bool> LogoutAsync(string refreshToken)
        {
            using var httpClient = httpClientFactory.CreateClient();

            var requestBody = new Dictionary<string, string>
            {
                { "client_id", _config.ClientId },
                { "client_secret", _config.ClientSecret },
                { "refresh_token", refreshToken }
            };

            var requestContent = new FormUrlEncodedContent(requestBody);
            var logoutEndpoint = $"{_config.HostName}/realms/{_config.Realm}/protocol/openid-connect/logout";

            var response = await httpClient.PostAsync(logoutEndpoint, requestContent);

            if (!response.IsSuccessStatusCode)
            {
                var responseContent = await response.Content.ReadAsStringAsync();
                if (response.StatusCode == HttpStatusCode.BadRequest)
                {
                    var errorResponse = JsonSerializer.Deserialize<ErrorResponseDto>(responseContent);
                    throw new Exception($"Logout failed: {errorResponse?.Error} - {errorResponse?.ErrorDescription}");
                }
                else
                {
                    throw new Exception($"Logout failed: {response.StatusCode} - {responseContent}");
                }
            }

            // 204 No Content = başarılı logout
            return response.StatusCode == HttpStatusCode.NoContent || response.IsSuccessStatusCode;
        }
        public async Task<bool> ForceLogoutUserAsync(string userId)
        {
            var adminToken = await GetAdminAccessTokenAsync();

            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            var logoutEndpoint = $"{_config.HostName}/admin/realms/{_config.Realm}/users/{userId}/logout";

            var response = await httpClient.PostAsync(logoutEndpoint, null);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                if (response.StatusCode == HttpStatusCode.NotFound)
                {
                    throw new Exception($"User not found with ID: {userId}");
                }
                else if (response.StatusCode == HttpStatusCode.Forbidden)
                {
                    throw new UnauthorizedAccessException("Insufficient permissions to logout user");
                }
                else
                {
                    throw new Exception($"Logout failed: {response.StatusCode} - {responseContent}");
                }
            }

            // 204 No Content = başarılı logout
            return response.StatusCode == HttpStatusCode.NoContent || response.IsSuccessStatusCode;
        }

        [Obsolete("Use GetAdminAccessTokenAsync instead")]
        public async Task<string> GetAccessToken()
        {
            return await GetAdminAccessTokenAsync();
        }
    }
}
