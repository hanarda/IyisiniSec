package service

import (
	"encoding/json"

	"IS.NotificationService/internal/domain/models"
	"IS.NotificationService/internal/dtos"
	"IS.NotificationService/internal/repository"
	"IS.NotificationService/internal/utils"
)

// Arayüz (interface) tanımı aynı kalabilir.
type NotificationService interface {
	CreateNotification(createNotificationDTO *dtos.CreateNotificationDTO) error
	GetNotificationByID(id string) (*dtos.GetNotificationByIDDTO, error)
	GetNotificationsByUser(userID string) ([]*dtos.GetNotificationsByUserDTO, error)
	GetUnReadNotificationsByUser(userID string) ([]*dtos.GetNotificationsByUserDTO, error)
	GetAdminNotifications() ([]*dtos.GetAdminNotificationsDTO, error)
	// ID'yi UpdateNotificationDTO'dan ayrı olarak alıyoruz, bu daha yaygın bir REST pratiğidir.
	UpdateNotificationStatus(id string, updateDTO *dtos.UpdateNotificationDTO) error
	DeleteNotification(id string) error
}

type notificationService struct {
	repo repository.NotificationRepository
}

func NewNotificationService(repo repository.NotificationRepository) NotificationService {
	return &notificationService{repo: repo}
}

// --- Service Metot Implementasyonları ---

func (s *notificationService) CreateNotification(dto *dtos.CreateNotificationDTO) error {
	// 1. DTO'nun esnek Payload'ını (interface{}) JSONB'ye (json.RawMessage) çevir
	payloadBytes, err := json.Marshal(dto.Payload)
	if err != nil {
		return err // Veya daha spesifik bir 'bad request' hatası
	}

	notification := &models.Notification{
		Type:         dto.Type,
		TargetUserID: dto.TargetUserID,
		Payload:      payloadBytes,
		Status:       "unread",
	}
	return s.repo.Create(notification)
}

func (s *notificationService) GetNotificationByID(id string) (*dtos.GetNotificationByIDDTO, error) {
	notification, err := s.repo.GetByID(id)
	if err != nil {
		return nil, err
	}

	return utils.MapToGetByIDDTO(notification), nil
}

func (s *notificationService) GetNotificationsByUser(userID string) ([]*dtos.GetNotificationsByUserDTO, error) {
	// Query builder'ı kullanarak kullanıcıya ait bildirimleri çek
	notifications, err := s.repo.Query().WhereUserID(userID).Find() // .OrderBy("created_at DESC") eklenebilir
	if err != nil {
		return nil, err
	}

	return utils.MapToByUserDTOList(notifications), nil
}

func (s *notificationService) GetUnReadNotificationsByUser(userID string) ([]*dtos.GetNotificationsByUserDTO, error) {

	notifications, err := s.repo.Query().
		WhereUserID(userID).
		WhereStatus("unread").
		Find() // .OrderBy("created_at DESC") eklenebilir

	if err != nil {
		return nil, err
	}
	return utils.MapToByUserDTOList(notifications), nil
}

func (s *notificationService) GetAdminNotifications() ([]*dtos.GetAdminNotificationsDTO, error) {
	// Örnek olarak: 'ADMIN_PENDING_APPROVAL' tipindeki okunmamış bildirimleri çek
	notifications, err := s.repo.Query().
		WhereType("ADMIN_PENDING_APPROVAL").
		WhereStatus("unread").
		Find() // .OrderBy("created_at DESC") eklenebilir

	if err != nil {
		return nil, err
	}
	return utils.MapToAdminDTOList(notifications), nil
}

func (s *notificationService) UpdateNotificationStatus(id string, dto *dtos.UpdateNotificationDTO) error {

	notification, err := s.repo.GetByID(id)
	if err != nil {
		return err
	}
	notification.Status = dto.Status // örn: "read"

	return s.repo.Update(notification)
}

func (s *notificationService) DeleteNotification(id string) error {
	return s.repo.Delete(id)
}
