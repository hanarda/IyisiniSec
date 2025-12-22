using IS.UserIAMService.Dtos;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.AspNetCore.Mvc;

namespace IS.UserIAMService.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class PreferencesController(
        IFavoriteProductService favoriteService,
        IDietaryPreferenceService dietaryService,
        IUserDietaryPreferenceService userDietaryService) : ControllerBase
    {
        #region FavoriteProducts

        [HttpGet("favorites/{userId}")]
        public async Task<IActionResult> GetUserFavorites(string userId)
        {
            var favorites = await favoriteService.GetUserFavoritesAsync(userId);
            return Ok(favorites);
        }

        [HttpPost("favorites")]
        public async Task<IActionResult> AddFavorite([FromBody] CreateFavoriteProductDto dto)
        {
            var result = await favoriteService.AddFavoriteAsync(dto);
            
            if (result == null)
                return BadRequest(new { success = false, message = "Product already in favorites" });

            return Created(string.Empty, new { success = true, data = result });
        }

        [HttpDelete("favorites/{userId}/{productId}")]
        public async Task<IActionResult> RemoveFavorite(string userId, string productId)
        {
            var result = await favoriteService.RemoveFavoriteAsync(userId, productId);
            
            if (!result)
                return NotFound(new { success = false, message = "Favorite not found" });

            return Ok(new { success = true, message = "Favorite removed" });
        }

        #endregion

        #region DietaryPreferences

        [HttpGet("dietary")]
        public async Task<IActionResult> GetAllDietaryPreferences()
        {
            var preferences = await dietaryService.GetAllAsync();
            return Ok(preferences);
        }

        [HttpGet("dietary/{id}")]
        public async Task<IActionResult> GetDietaryPreference(string id)
        {
            var preference = await dietaryService.GetByIdAsync(id);
            
            if (preference == null)
                return NotFound(new { success = false, message = "Preference not found" });

            return Ok(preference);
        }

        [HttpPost("dietary")]
        public async Task<IActionResult> CreateDietaryPreference([FromBody] CreateDietaryPreferenceDto dto)
        {
            var result = await dietaryService.CreateAsync(dto);
            return Created(string.Empty, new { success = true, data = result });
        }

        [HttpPut("dietary/{id}")]
        public async Task<IActionResult> UpdateDietaryPreference(string id, [FromBody] UpdateDietaryPreferenceDto dto)
        {
            var result = await dietaryService.UpdateAsync(id, dto);
            
            if (result == null)
                return NotFound(new { success = false, message = "Preference not found" });

            return Ok(new { success = true, data = result });
        }

        [HttpDelete("dietary/{id}")]
        public async Task<IActionResult> DeleteDietaryPreference(string id)
        {
            var result = await dietaryService.DeleteAsync(id);
            
            if (!result)
                return NotFound(new { success = false, message = "Preference not found" });

            return Ok(new { success = true, message = "Preference deleted" });
        }

        #endregion

        #region UserDietaryPreferences

        [HttpGet("user-dietary/{userId}")]
        public async Task<IActionResult> GetUserDietaryPreferences(string userId)
        {
            var preferences = await userDietaryService.GetUserPreferencesAsync(userId);
            return Ok(preferences);
        }

        [HttpPost("user-dietary")]
        public async Task<IActionResult> AddUserDietaryPreference([FromBody] CreateUserDietaryPreferenceDto dto)
        {
            var result = await userDietaryService.AddUserPreferenceAsync(dto);
            
            if (result == null)
                return BadRequest(new { success = false, message = "Preference not found or already added" });

            return Created(string.Empty, new { success = true, data = result });
        }

        [HttpDelete("user-dietary/{id}")]
        public async Task<IActionResult> RemoveUserDietaryPreference(string id)
        {
            var result = await userDietaryService.RemoveUserPreferenceAsync(id);
            
            if (!result)
                return NotFound(new { success = false, message = "User preference not found" });

            return Ok(new { success = true, message = "User preference removed" });
        }

        #endregion
    }
}
