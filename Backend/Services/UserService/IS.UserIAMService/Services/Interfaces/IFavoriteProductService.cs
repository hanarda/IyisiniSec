using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IFavoriteProductService
    {
        Task<List<string>> GetUserFavoritesAsync(string userId);
        Task<string?> AddFavoriteAsync(CreateFavoriteProductDto dto);
        Task<bool> RemoveFavoriteAsync(string userId, string productId);
    }
}
