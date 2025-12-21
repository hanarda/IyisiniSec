using System.Security.Claims;
using IS.UserIAMService.Context;
using IS.UserIAMService.Dtos;
using IS.UserIAMService.Entities;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.EntityFrameworkCore;

namespace IS.UserIAMService.Services
{
    public class HybridAuthService(UserPreferencesDbContext context) : IHybridAuthService
    {
        public async Task<bool> SyncUserAsync(ClaimsPrincipal userPrincipal, SyncUserDto? syncDto)
        {
            var keycloakId = userPrincipal.FindFirst(ClaimTypes.NameIdentifier)?.Value 
                             ?? userPrincipal.FindFirst("sub")?.Value;
            var email = userPrincipal.FindFirst(ClaimTypes.Email)?.Value
                        ?? userPrincipal.FindFirst("email")?.Value;

            if (string.IsNullOrEmpty(keycloakId) || string.IsNullOrEmpty(email))
            {
                throw new UnauthorizedAccessException("Invalid token: KeycloakId or Email is missing.");
            }

            var existingUser = await context.Users.AnyAsync(u => u.Id == keycloakId);

            if (existingUser)
            {
                // Login durumu - Kullanıcı zaten kayıtlı, sadece true dönüyoruz
                return true;
            }

            var firstName = userPrincipal.FindFirst(ClaimTypes.GivenName)?.Value
                ?? userPrincipal.FindFirst("given_name")?.Value ?? "";
            var lastName = userPrincipal.FindFirst(ClaimTypes.Surname)?.Value
                           ?? userPrincipal.FindFirst("family_name")?.Value ?? "";

            var username = email.Split('@')[0];

            var usernameExists = await context.Users.AnyAsync(u => u.Username == username);
            if (usernameExists)
            {
                username = $"{username}_{Guid.NewGuid().ToString()[..4]}";
            }

            var newUser = new User
            {
                Id = keycloakId,
                Username = username,
                Email = email,
                FirstName = firstName,
                LastName = lastName,
                CreatedAt = DateTime.UtcNow
            };

            await context.Users.AddAsync(newUser);

            // 3. Bulk Dietary Preferences Insert
            if (syncDto?.DietaryPreferenceIds != null && syncDto.DietaryPreferenceIds.Any())
            {
                var userPreferences = syncDto.DietaryPreferenceIds.Select(prefId => new UserDietaryPreference
                {
                    Id = Guid.NewGuid().ToString(),
                    UserId = keycloakId,
                    DietaryPreferenceId = prefId
                }).ToList();

                await context.UserDietaryPreferences.AddRangeAsync(userPreferences);
            }

            await context.SaveChangesAsync();

            return true;
        }
    }
}
