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
    public class KeyCloakUserService(
        IOptions<KeyCloakConfiguration> options,
        IHttpClientFactory httpClientFactory,
        IKeycloakService keycloakService) : IKeyCloakUserService
    {
        private readonly KeyCloakConfiguration _config = options.Value;

        private string AdminUsersEndpoint => $"{_config.HostName}/admin/realms/{_config.Realm}/users";

        public async Task<List<KeycloakUserDto>> GetAllUsersAsync(int page = 1, int pageSize = 10)
        {
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            // Page 1 = first 0, Page 2 = first 10, etc.
            var first = (page - 1) * pageSize;
            var endpoint = $"{AdminUsersEndpoint}?first={first}&max={pageSize}";
            
            var response = await httpClient.GetAsync(endpoint);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                throw new Exception($"Failed to get users: {response.StatusCode} - {responseContent}");
            }

            var users = JsonSerializer.Deserialize<List<KeycloakUserDto>>(responseContent);
            return users ?? new List<KeycloakUserDto>();
        }

        public async Task<int> GetUserCountAsync()
        {
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            var endpoint = $"{AdminUsersEndpoint}/count";
            var response = await httpClient.GetAsync(endpoint);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                throw new Exception($"Failed to get user count: {response.StatusCode} - {responseContent}");
            }

            return int.TryParse(responseContent, out var count) ? count : 0;
        }

        public async Task<KeycloakUserDto?> GetUserByIdAsync(string userId)
        {
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            var endpoint = $"{AdminUsersEndpoint}/{userId}";
            var response = await httpClient.GetAsync(endpoint);

            if (response.StatusCode == HttpStatusCode.NotFound)
            {
                return null;
            }

            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                throw new Exception($"Failed to get user: {response.StatusCode} - {responseContent}");
            }

            return JsonSerializer.Deserialize<KeycloakUserDto>(responseContent);
        }

        public async Task<List<KeycloakUserDto>> SearchUsersAsync(string? search, int page = 1, int pageSize = 10)
        {
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            var first = (page - 1) * pageSize;
            var endpoint = $"{AdminUsersEndpoint}?first={first}&max={pageSize}";
            
            if (!string.IsNullOrEmpty(search))
            {
                endpoint += $"&search={Uri.EscapeDataString(search)}";
            }

            var response = await httpClient.GetAsync(endpoint);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                throw new Exception($"Failed to search users: {response.StatusCode} - {responseContent}");
            }

            var users = JsonSerializer.Deserialize<List<KeycloakUserDto>>(responseContent);
            return users ?? new List<KeycloakUserDto>();
        }

        public async Task<bool> UpdateUserAsync(string userId, UpdateUserDto dto)
        {
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            // Mevcut kullanıcı bilgilerini al
            var existingUser = await GetUserByIdAsync(userId);
            if (existingUser == null)
            {
                throw new Exception($"User not found with ID: {userId}");
            }

            // Sadece gönderilen alanları güncelle
            var updatePayload = new Dictionary<string, object>
            {
                ["firstName"] = dto.FirstName ?? existingUser.FirstName ?? "",
                ["lastName"] = dto.LastName ?? existingUser.LastName ?? "",
                ["email"] = dto.Email ?? existingUser.Email ?? "",
                ["enabled"] = dto.Enabled ?? existingUser.Enabled,
                ["emailVerified"] = dto.EmailVerified ?? existingUser.EmailVerified
            };

            var jsonContent = JsonSerializer.Serialize(updatePayload);
            var content = new StringContent(jsonContent, Encoding.UTF8, "application/json");

            var endpoint = $"{AdminUsersEndpoint}/{userId}";
            var response = await httpClient.PutAsync(endpoint, content);

            if (response.StatusCode == HttpStatusCode.NotFound)
            {
                throw new Exception($"User not found with ID: {userId}");
            }

            if (!response.IsSuccessStatusCode)
            {
                var responseContent = await response.Content.ReadAsStringAsync();
                throw new Exception($"Failed to update user: {response.StatusCode} - {responseContent}");
            }

            return response.StatusCode == HttpStatusCode.NoContent;
        }

        public async Task<bool> UpdatePasswordAsync(string userId, UpdatePasswordDto dto)
        {
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            var passwordPayload = new
            {
                type = "password",
                temporary = dto.Temporary,
                value = dto.NewPassword
            };

            var jsonContent = JsonSerializer.Serialize(passwordPayload);
            var content = new StringContent(jsonContent, Encoding.UTF8, "application/json");

            var endpoint = $"{AdminUsersEndpoint}/{userId}/reset-password";
            var response = await httpClient.PutAsync(endpoint, content);

            if (response.StatusCode == HttpStatusCode.NotFound)
            {
                throw new Exception($"User not found with ID: {userId}");
            }

            if (!response.IsSuccessStatusCode)
            {
                var responseContent = await response.Content.ReadAsStringAsync();
                throw new Exception($"Failed to update password: {response.StatusCode} - {responseContent}");
            }

            return response.StatusCode == HttpStatusCode.NoContent;
        }

        public async Task<bool> DeleteUserAsync(string userId)
        {
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            var endpoint = $"{AdminUsersEndpoint}/{userId}";
            var response = await httpClient.DeleteAsync(endpoint);

            if (response.StatusCode == HttpStatusCode.NotFound)
            {
                throw new Exception($"User not found with ID: {userId}");
            }

            if (!response.IsSuccessStatusCode)
            {
                var responseContent = await response.Content.ReadAsStringAsync();
                throw new Exception($"Failed to delete user: {response.StatusCode} - {responseContent}");
            }

            return response.StatusCode == HttpStatusCode.NoContent;
        }

        public async Task<List<KeycloakUserDto>> GetLastRegisteredUsersAsync(int count = 5)
        {
            var totalCount = await GetUserCountAsync();
            if (totalCount == 0) return new List<KeycloakUserDto>();

            var first = Math.Max(0, totalCount - count);
            
            var adminToken = await keycloakService.GetAdminAccessTokenAsync();
            using var httpClient = httpClientFactory.CreateClient();
            httpClient.DefaultRequestHeaders.Authorization = new AuthenticationHeaderValue("Bearer", adminToken);

            // Keycloak genellikle artan sırada döndürür, bu yüzden son sayfayı alıyoruz
            var endpoint = $"{AdminUsersEndpoint}?first={first}&max={count}";
            var response = await httpClient.GetAsync(endpoint);
            var responseContent = await response.Content.ReadAsStringAsync();

            if (!response.IsSuccessStatusCode)
            {
                throw new Exception($"Failed to get last registered users: {response.StatusCode} - {responseContent}");
            }

            var users = JsonSerializer.Deserialize<List<KeycloakUserDto>>(responseContent);
            
            // Garantilemek için tarih azalan şekilde sıralayıp dönüyoruz
            return users?.OrderByDescending(u => u.CreatedTimestamp).ToList() ?? new List<KeycloakUserDto>();
        }
    }
}

