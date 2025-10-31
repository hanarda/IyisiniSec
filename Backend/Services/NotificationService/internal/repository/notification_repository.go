package repository

import (
	"IS.NotificationService/internal/domain/models"
	"gorm.io/gorm"
)

type NotificationRepository interface {
	Create(notification *models.Notification) error
	GetByID(id string) (*models.Notification, error)
	Update(notification *models.Notification) error
	Delete(id string) error

	// (query builder)
	Query() *NotificationQuery
}

type notificationRepo struct {
	db *gorm.DB
}

func NewNotificationRepository(db *gorm.DB) NotificationRepository {
	return &notificationRepo{db: db}
}

// --- Temel CRUD Metotları ---
func (r *notificationRepo) Create(notification *models.Notification) error {
	return r.db.Create(&notification).Error
}

func (r *notificationRepo) GetByID(id string) (*models.Notification, error) {
	var notification models.Notification

	if err := r.db.First(&notification, "id = ?", id).Error; err != nil {
		return nil, err
	}
	return &notification, nil
}

func (r *notificationRepo) Update(notification *models.Notification) error {
	return r.db.Save(notification).Error
}

func (r *notificationRepo) Delete(id string) error {
	return r.db.Delete(&models.Notification{}, "id = ?", id).Error
}

// --- Query Builder Başlatıcı ---
// Bu metot, service katmanının karmaşık sorgular oluşturmasını sağlar.
func (r *notificationRepo) Query() *NotificationQuery {
	return &NotificationQuery{
		db: r.db.Model(&models.Notification{}),
	}
}
