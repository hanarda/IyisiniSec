namespace IS.UserIAMService.Settings
{
    public class KeyCloakConfiguration
    {
        public string HostName { get; set; } = default!;
        public string ClientId { get; set; } = default!;
        public string Realm { get; set; } = default!;
        public string ClientSecret { get; set; } = default!;
        public string ClientUUID { get; set; } = default!;
        
        // AdminWeb - Confidential client
        public string AdminWebClientId { get; set; } = default!;
        public string AdminWebClientSecret { get; set; } = default!;
        
        // Mobile - Public client
        public string MobileClientId { get; set; } = default!;
    }
}

