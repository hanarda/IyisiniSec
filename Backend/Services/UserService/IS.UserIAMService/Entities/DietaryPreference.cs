namespace IS.UserIAMService.Entities
{
    public class DietaryPreference
    {
        public string Id { get; set; } = Guid.NewGuid().ToString();
        public string Name { get; set; } = default!; 
        public string? Description { get; set; }
        public DietaryPreferenceType Type { get; set; }
    }
}

