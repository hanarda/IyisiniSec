namespace IS.UserIAMService.Entities
{
    public class UserDietaryPreference
    {
        public string Id { get; set; } = Guid.NewGuid().ToString();
        public string UserId { get; set; } = default!;
        public string DietaryPreferenceId { get; set; } = default!;
        public DietaryPreference DietaryPreference { get; set; } = default!;
    }
}
