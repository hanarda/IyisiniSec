namespace IS.UserIAMService.Entities
{
    public class User
    {
        public string Id { get; set; } = default!; // Keycloak sub
        public string Username { get; set; } = default!;
        public string Email { get; set; } = default!;
        public string FirstName { get; set; } = default!;
        public string LastName { get; set; } = default!;
        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
    }
}
