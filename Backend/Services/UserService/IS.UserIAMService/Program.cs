using IS.UserIAMService.Context;
using IS.UserIAMService.Mappings;
using IS.UserIAMService.Services;
using IS.UserIAMService.Settings;
using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container.

builder.Services.AddControllers();
// Learn more about configuring Swagger/OpenAPI at https://aka.ms/aspnetcore/swashbuckle
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// KeyCloak Configuration
builder.Services.Configure<KeyCloakConfiguration>(builder.Configuration.GetSection("KeyCloakConfiguration"));
builder.Services.AddHttpClient();
builder.Services.AddScoped<KeycloakService>();

// PostgreSQL DbContext
builder.Services.AddDbContext<UserPreferencesDbContext>(options =>
    options.UseNpgsql(builder.Configuration.GetConnectionString("DefaultConnection")));

// AutoMapper
builder.Services.AddAutoMapper(typeof(MappingProfile));

// Preference Services
builder.Services.AddScoped<FavoriteProductService>();
builder.Services.AddScoped<DietaryPreferenceService>();
builder.Services.AddScoped<UserDietaryPreferenceService>();

var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseHttpsRedirection();

app.UseAuthorization();

app.MapControllers();

app.Run();
