using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IFavoriteProductService
    {
        Task<List<FavoriteProductDto>> GetUserFavoritesAsync(string userId);
        Task<FavoriteProductDto?> AddFavoriteAsync(CreateFavoriteProductDto dto);
        Task<bool> RemoveFavoriteAsync(string favoriteId);
    }
}
