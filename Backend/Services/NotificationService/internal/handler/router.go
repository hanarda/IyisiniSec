package handler

import "github.com/gin-gonic/gin"

func RegisterRoutes(router *gin.Engine, h *NotificationHandler) {

	// API'leri "v1" gibi bir grup altına almak iyi bir pratiktir
	api := router.Group("/api/v1/notifications")
	{
		api.POST("/", h.CreateNotification)

		api.GET("/:id", h.GetNotificationByID)
		api.DELETE("/:id", h.DeleteNotification)
		api.PUT("/:id/status", h.UpdateNotificationStatus)

		api.GET("/user/:userId", h.GetNotificationsByUser)
		api.GET("/user/:userId/unread", h.GetUnReadNotificationsByUser)

		api.GET("/admin", h.GetAdminNotifications)
	}
}
