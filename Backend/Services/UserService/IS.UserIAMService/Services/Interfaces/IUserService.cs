using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IUserService
    {
        /// <summary>
        /// Tüm kullanıcıları getirir (pagination destekli, 10'ar 10'ar)
        /// </summary>
        Task<List<KeycloakUserDto>> GetAllUsersAsync(int page = 1, int pageSize = 10);

        /// <summary>
        /// Kullanıcı sayısını getirir
        /// </summary>
        Task<int> GetUserCountAsync();

        /// <summary>
        /// ID ile kullanıcı getirir
        /// </summary>
        Task<KeycloakUserDto?> GetUserByIdAsync(string userId);

        /// <summary>
        /// Kullanıcı arar
        /// </summary>
        Task<List<KeycloakUserDto>> SearchUsersAsync(string? search, int page = 1, int pageSize = 10);

        /// <summary>
        /// Kullanıcı bilgilerini günceller
        /// </summary>
        Task<bool> UpdateUserAsync(string userId, UpdateUserDto dto);

        /// <summary>
        /// Kullanıcı şifresini günceller
        /// </summary>
        Task<bool> UpdatePasswordAsync(string userId, UpdatePasswordDto dto);

        /// <summary>
        /// Kullanıcıyı siler
        /// </summary>
        Task<bool> DeleteUserAsync(string userId);

        /// <summary>
        /// Son kayıt olan N kullanıcıyı getirir
        /// </summary>
        Task<List<KeycloakUserDto>> GetLastRegisteredUsersAsync(int count = 5);
    }
}

