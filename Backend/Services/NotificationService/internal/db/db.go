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

func GetDb(secrets map[string]string) (*gorm.DB, error) {
	db, err := createDb(secrets)
	if err != nil {
		return nil, err
	}
	return db, nil
}

func createDb(secrets map[string]string) (*gorm.DB, error) {

	if err := godotenv.Load(); err != nil {
		log.Println("No .env file found: ", err)
		// continue — environment variables may still be set elsewhere
	}

	dbHost := os.Getenv("DB_HOST")
	dbPort := os.Getenv("DB_PORT")

	connectionString := fmt.Sprintf("host=%s port=%s user=%s password=%s dbname=%s sslmode=require",
		dbHost,
		dbPort,
		secrets["username"],
		secrets["password"],
		secrets["dbname"],
	)

	db, err := gorm.Open(postgres.Open(connectionString), &gorm.Config{})
	if err != nil {
		return nil, fmt.Errorf("database connection failed: %w", err)
	}

	log.Println("✅ Database connected successfully")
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
