package main

import (
	"log"

	"IS.NotificationService/internal/db"
	"IS.NotificationService/internal/handler"
	"IS.NotificationService/internal/rabbitmq"
	"IS.NotificationService/internal/repository"
	"IS.NotificationService/internal/service"
	"IS.NotificationService/internal/websocket"
	"github.com/gin-gonic/gin"
)

func main() {

	database, err := db.GetDb()

	if err != nil {
		log.Fatal("Failed to connect to database: ", err)
	}

	if err := db.AutoMigrate(database); err != nil {
		log.Fatal(err)
	}

	//Katmanları Birbirine Bağla (Dependency Injection)

	notifRepo := repository.NewNotificationRepository(database)

	notifService := service.NewNotificationService(notifRepo)

	notifHandler := handler.NewNotificationHandler(notifService)

	// Initialize WebSocket Hub
	wsHub := websocket.NewHub()
	go wsHub.Run()
	log.Println("✅ WebSocket hub started")

	// Initialize WebSocket Handler
	wsHandler := websocket.NewHandler(wsHub)

	// Initialize RabbitMQ Consumer
	consumer, err := rabbitmq.NewConsumer(wsHub)
	if err != nil {
		log.Printf("⚠️ Failed to connect to RabbitMQ: %v (continuing without event consumption)", err)
	} else {
		defer consumer.Close()
		if err := consumer.StartConsuming(); err != nil {
			log.Printf("⚠️ Failed to start consuming: %v", err)
		}
	}

	router := gin.Default()

	// Register notification routes
	handler.RegisterRoutes(router, notifHandler)

	// Register WebSocket routes
	websocket.RegisterRoutes(router, wsHandler)

	log.Println("Notification service is ready!")
	log.Println("📡 WebSocket endpoint: ws://localhost:8080/ws/admin")

	if err := router.Run(":8080"); err != nil {
		log.Fatal("Failed to run server: ", err)
	}

}
