using IS.UserIAMService.Dtos;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.AspNetCore.Mvc;

namespace IS.UserIAMService.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class UsersController(IKeyCloakUserService userService, IUserService localUserService) : ControllerBase
    {

        [HttpGet("profile/{userId}")]
        public async Task<IActionResult> GetUserProfile(string userId)
        {
            try
            {
                var profile = await localUserService.GetUserProfileAsync(userId);
                if (profile == null)
                    return NotFound(new { success = false, message = "User profile not found in local database" });

                return Ok(new { success = true, data = profile });
            }
            catch (Exception ex)
            {
                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpGet]
        public async Task<IActionResult> GetAllUsers([FromQuery] int page = 1, [FromQuery] int pageSize = 10)
        {
            try
            {
                var users = await userService.GetAllUsersAsync(page, pageSize);
                var totalCount = await userService.GetUserCountAsync();
                var totalPages = (int)Math.Ceiling(totalCount / (double)pageSize);

                return Ok(new
                {
                    success = true,
                    data = users,
                    pagination = new
                    {
                        currentPage = page,
                        pageSize = pageSize,
                        totalCount = totalCount,
                        totalPages = totalPages,
                        hasNextPage = page < totalPages,
                        hasPreviousPage = page > 1
                    }
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpGet("latest")]
        public async Task<IActionResult> GetLastFiveUsers()
        {
            try
            {
                var users = await userService.GetLastRegisteredUsersAsync(5);
                return Ok(new { success = true, data = users });
            }
            catch (Exception ex)
            {
                return BadRequest(new { success = false, message = ex.Message });
            }
        }


        [HttpGet("count")]
        public async Task<IActionResult> GetUserCount()
        {
            try
            {
                var count = await userService.GetUserCountAsync();
                return Ok(new { success = true, data = count });
            }
            catch (Exception ex)
            {
                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpGet("{userId}")]
        public async Task<IActionResult> GetUserById(string userId)
        {
            try
            {
                var user = await userService.GetUserByIdAsync(userId);
                if (user == null)
                    return NotFound(new { success = false, message = "User not found" });

                return Ok(new { success = true, data = user });
            }
            catch (Exception ex)
            {
                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpGet("search")]
        public async Task<IActionResult> SearchUsers([FromQuery] string? search, [FromQuery] int page = 1, [FromQuery] int pageSize = 10)
        {
            try
            {
                var users = await userService.SearchUsersAsync(search, page, pageSize);
                return Ok(new
                {
                    success = true,
                    data = users,
                    pagination = new
                    {
                        currentPage = page,
                        pageSize = pageSize
                    }
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpPut("{userId}")]
        public async Task<IActionResult> UpdateUser(string userId, [FromBody] UpdateUserDto dto)
        {
            try
            {
                var result = await userService.UpdateUserAsync(userId, dto);
                if (result)
                    return Ok(new { success = true, message = "User updated successfully" });

                return BadRequest(new { success = false, message = "Failed to update user" });
            }
            catch (Exception ex)
            {
                if (ex.Message.Contains("not found"))
                    return NotFound(new { success = false, message = ex.Message });

                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpPut("{userId}/password")]
        public async Task<IActionResult> UpdatePassword(string userId, [FromBody] UpdatePasswordDto dto)
        {
            try
            {
                var result = await userService.UpdatePasswordAsync(userId, dto);
                if (result)
                    return Ok(new { success = true, message = "Password updated successfully" });

                return BadRequest(new { success = false, message = "Failed to update password" });
            }
            catch (Exception ex)
            {
                if (ex.Message.Contains("not found"))
                    return NotFound(new { success = false, message = ex.Message });

                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpDelete("{userId}")]
        public async Task<IActionResult> DeleteUser(string userId)
        {
            try
            {
                var result = await userService.DeleteUserAsync(userId);
                if (result)
                    return Ok(new { success = true, message = "User deleted successfully" });

                return BadRequest(new { success = false, message = "Failed to delete user" });
            }
            catch (Exception ex)
            {
                if (ex.Message.Contains("not found"))
                    return NotFound(new { success = false, message = ex.Message });

                return BadRequest(new { success = false, message = ex.Message });
            }
        }
    }
}
