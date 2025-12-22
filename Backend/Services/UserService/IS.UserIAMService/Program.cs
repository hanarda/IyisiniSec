using IS.UserIAMService.Context;
using IS.UserIAMService.Mappings;
using IS.UserIAMService.Services;
using IS.UserIAMService.Services.Interfaces;
using IS.UserIAMService.Settings;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container.

builder.Services.AddAuthentication(options =>
{
    options.DefaultAuthenticateScheme = JwtBearerDefaults.AuthenticationScheme;
    options.DefaultChallengeScheme = JwtBearerDefaults.AuthenticationScheme;
})
.AddJwtBearer(options =>
{
    // Keycloak adresin (adb reverse yaptýðýn 8080 portu)
    options.Authority = "http://localhost:8080/realms/iyisinisec-auth";
    options.RequireHttpsMetadata = false;
    options.TokenValidationParameters = new TokenValidationParameters
    {
        ValidateIssuer = true,
        ValidateAudience = false, // Keycloak audience (azp) bazen uyuþmayabilir, þimdilik false ideal
        ValidateLifetime = true,
        ValidIssuer = "http://localhost:8080/realms/iyisinisec-auth"
    };
});

builder.Services.AddAuthorization();

builder.Services.AddControllers();
// Learn more about configuring Swagger/OpenAPI at https://aka.ms/aspnetcore/swashbuckle
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// KeyCloak Configuration
builder.Services.Configure<KeyCloakConfiguration>(builder.Configuration.GetSection("KeyCloakConfiguration"));
builder.Services.AddHttpClient();

builder.Services.AddDbContext<UserPreferencesDbContext>(options =>
    options.UseNpgsql(builder.Configuration.GetConnectionString("DefaultConnection")));

builder.Services.AddAutoMapper(typeof(MappingProfile));

builder.Services.AddScoped<IKeycloakService, KeycloakService>();
builder.Services.AddScoped<IKeyCloakUserService, KeyCloakUserService>();
builder.Services.AddScoped<IUserService, UserService>();
builder.Services.AddScoped<IHybridAuthService, HybridAuthService>();
builder.Services.AddScoped<IFavoriteProductService, FavoriteProductService>();
builder.Services.AddScoped<IDietaryPreferenceService, DietaryPreferenceService>();
builder.Services.AddScoped<IUserDietaryPreferenceService, UserDietaryPreferenceService>();

var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseHttpsRedirection();

app.UseAuthentication();
app.UseAuthorization();


app.MapControllers();

app.Run();

