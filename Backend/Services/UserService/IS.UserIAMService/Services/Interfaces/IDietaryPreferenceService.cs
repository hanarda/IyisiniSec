using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IDietaryPreferenceService
    {
        Task<List<DietaryPreferenceDto>> GetAllAsync();
        Task<DietaryPreferenceDto?> GetByIdAsync(string id);
        Task<DietaryPreferenceDto> CreateAsync(CreateDietaryPreferenceDto dto);
        Task<DietaryPreferenceDto?> UpdateAsync(string id, UpdateDietaryPreferenceDto dto);
        Task<bool> DeleteAsync(string id);
    }
}
