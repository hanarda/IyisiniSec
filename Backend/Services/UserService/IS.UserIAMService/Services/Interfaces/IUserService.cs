using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IUserService
    {
        Task<UserDto?> GetUserByIdAsync(string userId);

        Task<bool> UpdateUserAsync(string userId, UpdateUserDto dto);

        Task<bool> DeleteUserAsync(string userId);

        Task<bool> CreateAsync(CreateUserDto dto);

        Task<UserProfileDto?> GetUserProfileAsync(string userId);
    }
}
