namespace IS.UserIAMService.Dtos
{
    public record RegisterDto(
        string UserName,
        string FirstName,
        string LastName,
        string Email,
        string Password)
    {
    }
}
