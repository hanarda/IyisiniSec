using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IKeyCloakUserService
    {
        Task<List<KeycloakUserDto>> GetAllUsersAsync(int page = 1, int pageSize = 10);

        Task<int> GetUserCountAsync();

        Task<KeycloakUserDto?> GetUserByIdAsync(string userId);

        Task<List<KeycloakUserDto>> SearchUsersAsync(string? search, int page = 1, int pageSize = 10);

        Task<bool> UpdateUserAsync(string userId, UpdateUserDto dto);

        Task<bool> UpdatePasswordAsync(string userId, UpdatePasswordDto dto);

        Task<bool> DeleteUserAsync(string userId);        
        Task<List<KeycloakUserDto>> GetLastRegisteredUsersAsync(int count = 5);
    }
}

