package rabbitmq

import (
	"encoding/json"
	"log"
	"os"

	"IS.NotificationService/internal/event"
	"IS.NotificationService/internal/websocket"
	"github.com/streadway/amqp"
)

type Consumer struct {
	conn    *amqp.Connection
	channel *amqp.Channel
	hub     *websocket.Hub
}

// NewConsumer creates a new RabbitMQ consumer
func NewConsumer(hub *websocket.Hub) (*Consumer, error) {
	rabbitURL := os.Getenv("RABBITMQ_URL")
	if rabbitURL == "" {
		rabbitURL = "amqp://guest:guest@localhost:5672/"
		log.Println("RabbitMQ URL not found, using default: ", rabbitURL)
	}

	conn, err := amqp.Dial(rabbitURL)
	if err != nil {
		return nil, err
	}

	channel, err := conn.Channel()
	if err != nil {
		conn.Close()
		return nil, err
	}

	return &Consumer{
		conn:    conn,
		channel: channel,
		hub:     hub,
	}, nil
}

// StartConsuming starts consuming messages from the csv-processed-event-queue
func (c *Consumer) StartConsuming() error {
	queueName := "csv-processed-event-queue"

	// Declare the queue to ensure it exists
	_, err := c.channel.QueueDeclare(
		queueName, // name
		true,      // durable
		false,     // delete when unused
		false,     // exclusive
		false,     // no-wait
		nil,       // arguments
	)
	if err != nil {
		return err
	}

	msgs, err := c.channel.Consume(
		queueName, // queue
		"",        // consumer tag
		false,     // auto-ack (false for manual ack)
		false,     // exclusive
		false,     // no-local
		false,     // no-wait
		nil,       // args
	)
	if err != nil {
		return err
	}

	log.Printf("✅ Started consuming from queue: %s", queueName)

	go func() {
		for msg := range msgs {
			c.handleMessage(msg)
		}
	}()

	return nil
}

// handleMessage processes incoming RabbitMQ messages
func (c *Consumer) handleMessage(msg amqp.Delivery) {
	var csvEvent event.CsvProcessedEvent

	err := json.Unmarshal(msg.Body, &csvEvent)
	if err != nil {
		log.Printf("❌ Failed to unmarshal message: %v", err)
		msg.Nack(false, false) // Don't requeue malformed messages
		return
	}

	log.Printf("📨 Received CsvProcessedEvent: IsSuccess=%v, Message=%s", csvEvent.IsSuccess, csvEvent.Message)

	// Create notification message for WebSocket clients
	notification := map[string]interface{}{
		"type":      "csv_processed",
		"isSuccess": csvEvent.IsSuccess,
		"message":   csvEvent.Message,
	}

	notificationJSON, err := json.Marshal(notification)
	if err != nil {
		log.Printf("❌ Failed to marshal notification: %v", err)
		msg.Nack(false, true) // Requeue on marshal error
		return
	}

	// Broadcast to all connected WebSocket clients
	c.hub.Broadcast(notificationJSON)
	log.Printf("📤 Broadcasted notification to %d clients", c.hub.GetClientCount())

	// Acknowledge the message
	msg.Ack(false)
}

// Close closes the RabbitMQ connection
func (c *Consumer) Close() {
	if c.channel != nil {
		c.channel.Close()
	}
	if c.conn != nil {
		c.conn.Close()
	}
}
