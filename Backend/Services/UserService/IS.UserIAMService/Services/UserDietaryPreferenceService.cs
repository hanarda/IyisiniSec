using AutoMapper;
using IS.UserIAMService.Context;
using IS.UserIAMService.Dtos;
using IS.UserIAMService.Entities;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.EntityFrameworkCore;

namespace IS.UserIAMService.Services
{
    public class UserDietaryPreferenceService(UserPreferencesDbContext context, IMapper mapper) : IUserDietaryPreferenceService
    {
        public async Task<List<UserDietaryPreferenceDto>> GetUserPreferencesAsync(string userId)
        {
            var preferences = await context.UserDietaryPreferences
                .Include(p => p.DietaryPreference)
                .Where(p => p.UserId == userId)
                .ToListAsync();

            return mapper.Map<List<UserDietaryPreferenceDto>>(preferences);
        }

        public async Task<UserDietaryPreferenceDto?> AddUserPreferenceAsync(CreateUserDietaryPreferenceDto dto)
        {
            // Check if preference exists
            var preferenceExists = await context.DietaryPreferences
                .AnyAsync(p => p.Id == dto.DietaryPreferenceId);

            if (!preferenceExists)
                return null;

            // Check if already added
            var exists = await context.UserDietaryPreferences
                .AnyAsync(p => p.UserId == dto.UserId && p.DietaryPreferenceId == dto.DietaryPreferenceId);

            if (exists)
                return null;

            var userPreference = mapper.Map<UserDietaryPreference>(dto);
            userPreference.Id = Guid.NewGuid().ToString();

            context.UserDietaryPreferences.Add(userPreference);
            await context.SaveChangesAsync();

            // Reload with navigation property
            await context.Entry(userPreference).Reference(p => p.DietaryPreference).LoadAsync();

            return mapper.Map<UserDietaryPreferenceDto>(userPreference);
        }

        public async Task<bool> RemoveUserPreferenceAsync(string userPreferenceId)
        {
            var userPreference = await context.UserDietaryPreferences.FindAsync(userPreferenceId);

            if (userPreference == null)
                return false;

            context.UserDietaryPreferences.Remove(userPreference);
            await context.SaveChangesAsync();

            return true;
        }
    }
}
