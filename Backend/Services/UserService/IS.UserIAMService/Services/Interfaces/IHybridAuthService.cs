using System.Security.Claims;
using IS.UserIAMService.Dtos;

namespace IS.UserIAMService.Services.Interfaces
{
    public interface IHybridAuthService
    {
        /// <summary>
        /// Keycloak'tan gelen token bilgilerini yerel veritabanı ile senkronize eder.
        /// Kullanıcı yoksa oluşturur (Register), varsa sadece giriş (Login) kabul eder.
        /// </summary>
        Task<bool> SyncUserAsync(ClaimsPrincipal userPrincipal, SyncUserDto? syncDto);
    }
}
