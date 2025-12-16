using IS.UserIAMService.Dtos;
using IS.UserIAMService.Services;
using Microsoft.AspNetCore.Mvc;

namespace IS.UserIAMService.Controllers
{
    [Route("api/[controller]/[action]")]
    [ApiController]
    public class AuthController(KeycloakService keycloakService) : ControllerBase
    {
        [HttpPost]
        public async Task<IActionResult> Login([FromBody] LoginDto loginDto)
        {
            try
            {
                var tokenResponse = await keycloakService.LoginAsync(loginDto.Username, loginDto.Password);
                return Ok(new
                {
                    success = true,
                    message = "Login successful",
                    data = tokenResponse
                });
            }
            catch (UnauthorizedAccessException ex)
            {
                return Unauthorized(new
                {
                    success = false,
                    message = ex.Message
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    success = false,
                    message = ex.Message
                });
            }
        }

        [HttpPost]
        public async Task<IActionResult> Register([FromBody] RegisterDto registerDto)
        {
            try
            {
                var result = await keycloakService.RegisterUserAsync(registerDto);
                
                if (result)
                {
                    return Created(string.Empty, new
                    {
                        success = true,
                        message = "User registered successfully"
                    });
                }

                return BadRequest(new
                {
                    success = false,
                    message = "Registration failed"
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    success = false,
                    message = ex.Message
                });
            }
        }

        [HttpPost]
        public async Task<IActionResult> RefreshToken([FromBody] RefreshTokenDto refreshTokenDto)
        {
            try
            {
                var tokenResponse = await keycloakService.RefreshTokenAsync(refreshTokenDto.RefreshToken);
                return Ok(new
                {
                    success = true,
                    message = "Token refreshed successfully",
                    data = tokenResponse
                });
            }
            catch (UnauthorizedAccessException ex)
            {
                return Unauthorized(new
                {
                    success = false,
                    message = ex.Message
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    success = false,
                    message = ex.Message
                });
            }
        }
        /// <summary>
        /// Kullanıcı logout - refresh token ile kendi oturumunu sonlandırır
        /// </summary>
        [HttpPost]
        public async Task<IActionResult> Logout([FromBody] RefreshTokenDto logoutDto)
        {
            try
            {
                var result = await keycloakService.LogoutAsync(logoutDto.RefreshToken);
                
                if (result)
                {
                    return Ok(new
                    {
                        success = true,
                        message = "User logged out successfully"
                    });
                }

                return BadRequest(new
                {
                    success = false,
                    message = "Logout failed"
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    success = false,
                    message = ex.Message
                });
            }
        }

        /// <summary>
        /// Admin zorla logout - kullanıcının TÜM oturumlarını sonlandırır
        /// </summary>
        [HttpPost]
        public async Task<IActionResult> ForceLogout([FromBody] LogoutDto logoutDto)
        {
            try
            {
                var result = await keycloakService.ForceLogoutUserAsync(logoutDto.UserId);
                
                if (result)
                {
                    return Ok(new
                    {
                        success = true,
                        message = "User force logged out from all sessions"
                    });
                }

                return BadRequest(new
                {
                    success = false,
                    message = "Force logout failed"
                });
            }
            catch (UnauthorizedAccessException ex)
            {
                return Unauthorized(new
                {
                    success = false,
                    message = ex.Message
                });
            }
            catch (Exception ex)
            {
                return BadRequest(new
                {
                    success = false,
                    message = ex.Message
                });
            }
        }
    }
}
