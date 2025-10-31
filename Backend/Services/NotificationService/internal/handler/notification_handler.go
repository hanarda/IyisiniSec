package handler

import (
	"net/http"

	"errors"

	"IS.NotificationService/internal/dtos"
	"IS.NotificationService/internal/service"
	"github.com/gin-gonic/gin"
	"gorm.io/gorm"
)

type NotificationHandler struct {
	service service.NotificationService
}

func NewNotificationHandler(s service.NotificationService) *NotificationHandler {
	return &NotificationHandler{service: s}
}

func (h *NotificationHandler) CreateNotification(c *gin.Context) {
	var dto dtos.CreateNotificationDTO

	if err := c.ShouldBindJSON(&dto); err != nil {
		c.JSON(400, gin.H{"error": "Invalid request body"})
		return
	}

	if err := h.service.CreateNotification(&dto); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to create notification"})
		return
	}

	c.JSON(http.StatusCreated, gin.H{"message": "Notification created successfully"})
}

func (h *NotificationHandler) GetNotificationByID(c *gin.Context) {
	id := c.Param("id")
	notification, err := h.service.GetNotificationByID(id)
	if err != nil {
		// GORM'un "bulunamadı" hatasını kontrol et ve 404 dön
		if errors.Is(err, gorm.ErrRecordNotFound) {
			c.JSON(http.StatusNotFound, gin.H{"error": "Notification not found"})
			return
		}
		// Diğer tüm hatalar için 500 dön
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to retrieve notification: " + err.Error()})
		return
	}

	c.JSON(http.StatusOK, notification)
}

// GetNotificationsByUser, HTTP GET /user/:userId isteğini karşılar
func (h *NotificationHandler) GetNotificationsByUser(c *gin.Context) {
	userID := c.Param("userId")

	notifications, err := h.service.GetNotificationsByUser(userID)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to retrieve user notifications: " + err.Error()})
		return
	}

	// Liste boş olsa bile 200 OK ve boş bir [] listesi döner
	c.JSON(http.StatusOK, notifications)
}

// GetUnReadNotificationsByUser, HTTP GET /user/:userId/unread isteğini karşılar
func (h *NotificationHandler) GetUnReadNotificationsByUser(c *gin.Context) {
	userID := c.Param("userId")

	notifications, err := h.service.GetUnReadNotificationsByUser(userID)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to retrieve unread notifications: " + err.Error()})
		return
	}

	c.JSON(http.StatusOK, notifications)
}

// GetAdminNotifications, HTTP GET /admin isteğini karşılar
func (h *NotificationHandler) GetAdminNotifications(c *gin.Context) {
	notifications, err := h.service.GetAdminNotifications()
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to retrieve admin notifications: " + err.Error()})
		return
	}

	c.JSON(http.StatusOK, notifications)
}

// UpdateNotificationStatus, HTTP PUT /:id/status isteğini karşılar
func (h *NotificationHandler) UpdateNotificationStatus(c *gin.Context) {
	id := c.Param("id")

	var dto dtos.UpdateNotificationDTO
	if err := c.ShouldBindJSON(&dto); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "Invalid input: " + err.Error()})
		return
	}

	if err := h.service.UpdateNotificationStatus(id, &dto); err != nil {
		if errors.Is(err, gorm.ErrRecordNotFound) {
			c.JSON(http.StatusNotFound, gin.H{"error": "Notification not found"})
			return
		}
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to update notification status: " + err.Error()})
		return
	}

	c.JSON(http.StatusOK, gin.H{"message": "Notification status updated"})
}

// DeleteNotification, HTTP DELETE /:id isteğini karşılar
func (h *NotificationHandler) DeleteNotification(c *gin.Context) {
	id := c.Param("id")

	if err := h.service.DeleteNotification(id); err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to delete notification: " + err.Error()})
		return
	}

	// Silme işleminde genelde 204 No Content dönülür (içerik yok)
	c.Status(http.StatusNoContent)
}
