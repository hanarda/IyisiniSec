package db

import (
	"fmt"
	"log"
	"os"

	"IS.NotificationService/internal/domain/models"
	"github.com/joho/godotenv"
	"gorm.io/driver/postgres"
	"gorm.io/gorm"
)

type PostgresDb struct {
	Db *gorm.DB
}

func GetDb() (*gorm.DB, error) {
	db, err := createDb()
	if err != nil {
		return nil, err
	}
	return db, nil
}

func createDb() (*gorm.DB, error) {

	// Try loading .env from multiple possible locations
	envPath := "../../.env"
	envLoaded := false
	if err := godotenv.Load(envPath); err == nil {
		envLoaded = true
	}

	if !envLoaded {
		log.Println("No .env file found, using system environment variables")
	}

	// Neon PostgreSQL connection URL from environment
	databaseURL := os.Getenv("NEON_DB_URL")
	if databaseURL == "" {
		return nil, fmt.Errorf("NEON_DB_URL environment variable is not set")
	}

	db, err := gorm.Open(postgres.Open(databaseURL), &gorm.Config{})
	if err != nil {
		return nil, fmt.Errorf("database connection failed: %w", err)
	}

	log.Println("✅ Database connected successfully (Neon PostgreSQL)")
	return db, nil
}

func AutoMigrate(db *gorm.DB) error {
	err := db.AutoMigrate(&models.Notification{})
	if err != nil {
		return fmt.Errorf("migration failed: %w", err)
	}
	log.Println("✅ Database migration completed")
	return nil
}
