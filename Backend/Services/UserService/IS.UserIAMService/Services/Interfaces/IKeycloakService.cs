using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IKeycloakService
    {
        Task<KeycloakTokenResponse> LoginAsync(string username, string password, bool isAdminWeb = false);
        Task<bool> RegisterUserAsync(RegisterDto registerDto);
        Task<string> GetAdminAccessTokenAsync();
        Task<KeycloakTokenResponse> RefreshTokenAsync(string refreshToken);
        Task<bool> LogoutAsync(string refreshToken);
        Task<bool> ForceLogoutUserAsync(string userId);
        String RedirectToGoogle();
    }
}
