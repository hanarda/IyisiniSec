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
        public async Task<List<string>> GetUserFavoritesAsync(string userId)
        {
            return await context.FavoriteProducts
                .Where(f => f.UserId == userId)
                .Select(f => f.ProductId)
                .ToListAsync();
        }

        public async Task<string?> AddFavoriteAsync(CreateFavoriteProductDto dto)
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

            return favorite.Id;
        }

        public async Task<bool> RemoveFavoriteAsync(string userId, string productId)
        {
            var favorite = await context.FavoriteProducts
                .FirstOrDefaultAsync(f => f.UserId == userId && f.ProductId == productId);

            if (favorite == null)
                return false;

            context.FavoriteProducts.Remove(favorite);
            await context.SaveChangesAsync();

            return true;
        }
    }
}
