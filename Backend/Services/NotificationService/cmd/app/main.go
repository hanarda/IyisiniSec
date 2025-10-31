package main

import (
	"log"

	"IS.NotificationService/internal/db"
	"IS.NotificationService/internal/handler"
	"IS.NotificationService/internal/repository"
	"IS.NotificationService/internal/service"
	"github.com/gin-gonic/gin"
)

func main() {

	secrets := db.GetSecretValue()
	database, err := db.GetDb(secrets)

	if err != nil {
		log.Fatal("Failed to fetch Db secrets: ", err)
	}

	if err := db.AutoMigrate(database); err != nil {
		log.Fatal(err)
	}

	//Katmanları Birbirine Bağla (Dependency Injection)

	notifRepo := repository.NewNotificationRepository(database)

	notifService := service.NewNotificationService(notifRepo)

	notifHandler := handler.NewNotificationHandler(notifService)

	router := gin.Default()

	handler.RegisterRoutes(router, notifHandler)

	log.Println("Notification service is ready!")

	if err := router.Run(":8080"); err != nil {
		log.Fatal("Failed to run server: ", err)
	}

}
