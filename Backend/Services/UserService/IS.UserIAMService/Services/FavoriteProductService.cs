using AutoMapper;
using IS.UserIAMService.Context;
using IS.UserIAMService.Dtos;
using IS.UserIAMService.Entities;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.EntityFrameworkCore;

namespace IS.UserIAMService.Services
{
    public class FavoriteProductService(UserPreferencesDbContext context, IMapper mapper) : IFavoriteProductService
    {
        public async Task<List<FavoriteProductDto>> GetUserFavoritesAsync(string userId)
        {
            var favorites = await context.FavoriteProducts
                .Where(f => f.UserId == userId)
                .ToListAsync();

            return mapper.Map<List<FavoriteProductDto>>(favorites);
        }

        public async Task<FavoriteProductDto?> AddFavoriteAsync(CreateFavoriteProductDto dto)
        {
            var exists = await context.FavoriteProducts
                .AnyAsync(f => f.UserId == dto.UserId && f.ProductId == dto.ProductId);

            if (exists)
                return null;

            var favorite = mapper.Map<FavoriteProduct>(dto);
            favorite.Id = Guid.NewGuid().ToString();
            favorite.CreatedAt = DateTime.UtcNow;

            context.FavoriteProducts.Add(favorite);
            await context.SaveChangesAsync();

            return mapper.Map<FavoriteProductDto>(favorite);
        }

        public async Task<bool> RemoveFavoriteAsync(string favoriteId)
        {
            var favorite = await context.FavoriteProducts.FindAsync(favoriteId);

            if (favorite == null)
                return false;

            context.FavoriteProducts.Remove(favorite);
            await context.SaveChangesAsync();

            return true;
        }
    }
}
