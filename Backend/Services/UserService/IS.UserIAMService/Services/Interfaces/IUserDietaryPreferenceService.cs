using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IUserDietaryPreferenceService
    {
        Task<List<UserDietaryPreferenceDto>> GetUserPreferencesAsync(string userId);
        Task<UserDietaryPreferenceDto?> AddUserPreferenceAsync(CreateUserDietaryPreferenceDto dto);
        Task<bool> RemoveUserPreferenceAsync(string userPreferenceId);
    }
}
