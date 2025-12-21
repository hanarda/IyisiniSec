using System.Security.Claims;
using IS.UserIAMService.Dtos;
using IS.UserIAMService.Services.Interfaces;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace IS.UserIAMService.Controllers
{
    [Route("api/[controller]/[action]")]
    [ApiController]
    public class AuthController(IKeycloakService keycloakService, IHybridAuthService hybridAuthService, IUserService userService) : ControllerBase
    {

        public IActionResult RedirectToGoogle()
        {
            var keycloakUrl = keycloakService.RedirectToGoogle();

            return Redirect(keycloakUrl); 
        }

        [HttpPost]
        [Authorize]
        public async Task<IActionResult> SyncGoogleUser([FromBody] SyncUserDto? syncDto)
        {
            try
            {
                var result = await hybridAuthService.SyncUserAsync(User, syncDto);
                return Ok(new { success = true, message = "User sync successful" });
            }
            catch (UnauthorizedAccessException ex)
            {
                return Unauthorized(new { success = false, message = ex.Message });
            }
            catch (Exception ex)
            {
                return BadRequest(new { success = false, message = ex.Message });
            }
        }

        [HttpPost]
        public async Task<IActionResult> LoginMobile([FromBody] LoginDto loginDto)
        {
            return await HandleLoginAsync(loginDto, isAdminWeb: false);
        }

        [HttpPost]
        public async Task<IActionResult> LoginAdminWeb([FromBody] LoginDto loginDto)
        {
            return await HandleLoginAsync(loginDto, isAdminWeb: true);
        }

        private async Task<IActionResult> HandleLoginAsync(LoginDto loginDto, bool isAdminWeb)
        {
            try
            {
                var tokenResponse = await keycloakService.LoginAsync(loginDto.Username, loginDto.Password, isAdminWeb);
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
                    var userDto = new CreateUserDto(
                        registerDto.UserName,
                        registerDto.Email,
                        registerDto.FirstName,
                        registerDto.LastName
                    );

                    await userService.CreateAsync(userDto);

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
