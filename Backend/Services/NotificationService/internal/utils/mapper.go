package utils

import (
	"IS.NotificationService/internal/domain/models"
	"IS.NotificationService/internal/dtos"
)

func MapToGetByIDDTO(n *models.Notification) *dtos.GetNotificationByIDDTO {
	return &dtos.GetNotificationByIDDTO{
		ID:           n.ID,
		Status:       n.Status,
		Type:         n.Type,
		TargetUserID: n.TargetUserID, // Pointer olduğu için doğrudan atanabilir
		Payload:      n.Payload,      // json.RawMessage olduğu için doğrudan atanabilir
		CreatedAt:    n.CreatedAt,
	}
}

func MapToByUserDTOList(notifications []*models.Notification) []*dtos.GetNotificationsByUserDTO {
	dtosList := make([]*dtos.GetNotificationsByUserDTO, 0, len(notifications))
	for _, n := range notifications {
		dtosList = append(dtosList, &dtos.GetNotificationsByUserDTO{
			ID:        n.ID,
			Status:    n.Status,
			Type:      n.Type,
			Payload:   n.Payload,
			CreatedAt: n.CreatedAt,
		})
	}
	return dtosList
}

func MapToAdminDTOList(notifications []*models.Notification) []*dtos.GetAdminNotificationsDTO {
	dtosList := make([]*dtos.GetAdminNotificationsDTO, 0, len(notifications))
	for _, n := range notifications {
		dtosList = append(dtosList, &dtos.GetAdminNotificationsDTO{
			ID:        n.ID,
			Status:    n.Status,
			Type:      n.Type,
			Payload:   n.Payload,
			CreatedAt: n.CreatedAt,
		})
	}
	return dtosList
}
