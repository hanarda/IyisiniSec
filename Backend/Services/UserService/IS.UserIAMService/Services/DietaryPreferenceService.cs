using AutoMapper;
using IS.UserIAMService.Context;
using IS.UserIAMService.Dtos;
using IS.UserIAMService.Entities;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.EntityFrameworkCore;

namespace IS.UserIAMService.Services
{
    public class DietaryPreferenceService(UserPreferencesDbContext context, IMapper mapper) : IDietaryPreferenceService
    {
        public async Task<List<DietaryPreferenceDto>> GetAllAsync()
        {
            var preferences = await context.DietaryPreferences.ToListAsync();
            return mapper.Map<List<DietaryPreferenceDto>>(preferences);
        }

        public async Task<DietaryPreferenceDto?> GetByIdAsync(string id)
        {
            var preference = await context.DietaryPreferences.FindAsync(id);
            return preference == null ? null : mapper.Map<DietaryPreferenceDto>(preference);
        }

        public async Task<DietaryPreferenceDto> CreateAsync(CreateDietaryPreferenceDto dto)
        {
            var preference = mapper.Map<DietaryPreference>(dto);
            preference.Id = Guid.NewGuid().ToString();

            context.DietaryPreferences.Add(preference);
            await context.SaveChangesAsync();

            return mapper.Map<DietaryPreferenceDto>(preference);
        }

        public async Task<DietaryPreferenceDto?> UpdateAsync(string id, UpdateDietaryPreferenceDto dto)
        {
            var preference = await context.DietaryPreferences.FindAsync(id);
            if (preference == null)
                return null;

            preference.Name = dto.Name;
            preference.Description = dto.Description;
            preference.Type = dto.Type;

            await context.SaveChangesAsync();

            return mapper.Map<DietaryPreferenceDto>(preference);
        }

        public async Task<bool> DeleteAsync(string id)
        {
            var preference = await context.DietaryPreferences.FindAsync(id);
            if (preference == null)
                return false;

            context.DietaryPreferences.Remove(preference);
            await context.SaveChangesAsync();

            return true;
        }
    }
}
