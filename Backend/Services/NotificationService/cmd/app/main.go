package main

import (
	"log"
	"net/http"

	"IS.NotificationService/internal/db"
)

func main() {

	secrets := db.GetSecretValue()
	db, err := db.GetDb(secrets)

	if err != nil {
		log.Fatal("Failed to fetch Db secrets: ", err)
	}

	if err := db.AutoMigrate(db); err != nil {
		log.Fatal(err)
	}

	log.Println("Notification service is ready!")
	http.ListenAndServe(":8080", nil)

}
