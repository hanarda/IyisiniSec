using IS.UserIAMService.Context;
using IS.UserIAMService.Dtos;
using IS.UserIAMService.Entities;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.EntityFrameworkCore;

namespace IS.UserIAMService.Services
{
    public class UserService(UserPreferencesDbContext context) : IUserService
    {
        public async Task<UserDto?> GetUserByIdAsync(string userId)
        {
            var user = await context.Users.FindAsync(userId);
            return user == null ? null : new UserDto(user.Id, user.Username, user.Email, user.FirstName, user.LastName);
        }

        public async Task<bool> UpdateUserAsync(string userId, UpdateUserDto dto)
        {
            var user = await context.Users.FindAsync(userId);
            if (user == null) return false;

            user.FirstName = dto.FirstName ?? user.FirstName;
            user.LastName = dto.LastName ?? user.LastName;
            user.Email = dto.Email ?? user.Email;

            await context.SaveChangesAsync();
            return true;
        }

        public async Task<bool> DeleteUserAsync(string userId)
        {
            var user = await context.Users.FindAsync(userId);
            if (user == null) return false;

            context.Users.Remove(user);
            await context.SaveChangesAsync();
            return true;
        }

        public async Task<bool> CreateAsync(CreateUserDto dto)
        {
            var user = new User
            {
                Username = dto.Username,
                Email = dto.Email,
                FirstName = dto.FirstName,
                LastName = dto.LastName,
                CreatedAt = DateTime.UtcNow
            };

            await context.Users.AddAsync(user);
            await context.SaveChangesAsync();

            return true;
        }

        public async Task<UserProfileDto?> GetUserProfileAsync(string userId)
        {
            var user = await context.Users
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null) return null;

            var dietaryPreferences = await context.UserDietaryPreferences
                .Where(udp => udp.UserId == userId)
                .Include(udp => udp.DietaryPreference)
                .Select(udp => new UserDietaryPreferenceDto(
                    udp.DietaryPreferenceId,
                    udp.DietaryPreference.Name,
                    udp.DietaryPreference.Type))
                .ToListAsync();

            return new UserProfileDto(
                user.Id,
                user.Username,
                user.Email,
                user.FirstName,
                user.LastName,
                user.CreatedAt,
                dietaryPreferences);
        }
    }
}