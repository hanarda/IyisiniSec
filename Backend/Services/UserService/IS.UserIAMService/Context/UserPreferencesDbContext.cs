using IS.UserIAMService.Entities;
using Microsoft.EntityFrameworkCore;

namespace IS.UserIAMService.Context
{
    public class UserPreferencesDbContext : DbContext
    {
        public UserPreferencesDbContext(DbContextOptions<UserPreferencesDbContext> options) 
            : base(options)
        {
        }

        public DbSet<FavoriteProduct> FavoriteProducts { get; set; }
        public DbSet<DietaryPreference> DietaryPreferences { get; set; }
        public DbSet<UserDietaryPreference> UserDietaryPreferences { get; set; }
        public DbSet<User> Users { get; set; }

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            base.OnModelCreating(modelBuilder);

            // User - Keycloak Id as PK, Email and Username as Unique
            modelBuilder.Entity<User>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.HasIndex(e => e.Email).IsUnique();
                entity.HasIndex(e => e.Username).IsUnique();
            });

            // FavoriteProduct - UserId + ProductId unique constraint
            modelBuilder.Entity<FavoriteProduct>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.HasIndex(e => new { e.UserId, e.ProductId }).IsUnique();
            });

            // DietaryPreference
            modelBuilder.Entity<DietaryPreference>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.HasIndex(e => e.Name).IsUnique();
            });

            // UserDietaryPreference - UserId + DietaryPreferenceId unique constraint
            modelBuilder.Entity<UserDietaryPreference>(entity =>
            {
                entity.HasKey(e => e.Id);
                entity.HasIndex(e => new { e.UserId, e.DietaryPreferenceId }).IsUnique();
                
                entity.HasOne(e => e.DietaryPreference)
                    .WithMany()
                    .HasForeignKey(e => e.DietaryPreferenceId);
            });
        }

    }
}
