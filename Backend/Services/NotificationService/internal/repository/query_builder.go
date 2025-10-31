package repository

import (
	"IS.NotificationService/internal/domain/models"
	"gorm.io/gorm"
)

// NotificationQuery, GORM sorgularını zincirleme (chaining) yöntemiyle oluşturmak için kullanılır.
type NotificationQuery struct {
	db *gorm.DB
}

// --- Filtre Metotları (Chainable) ---
// Bu metotlar sorguyu oluşturur ve *NotificationQuery döndürerek zincirlemeye izin verir.

func (q *NotificationQuery) WhereUserID(userID string) *NotificationQuery {
	q.db = q.db.Where("target_user_id = ?", userID)
	return q
}

func (q *NotificationQuery) WhereType(notifType string) *NotificationQuery {
	q.db = q.db.Where("type = ?", notifType)
	return q
}

func (q *NotificationQuery) WhereStatus(status string) *NotificationQuery {
	q.db = q.db.Where("status = ?", status)
	return q
}

// Find, oluşturulan sorguyu çalıştırır ve bir notification listesi döndürür.
func (q *NotificationQuery) Find() ([]*models.Notification, error) {
	var notifications []*models.Notification
	if err := q.db.Find(&notifications).Error; err != nil {
		return nil, err
	}
	return notifications, nil
}

// First, oluşturulan sorguyu çalıştırır ve bulunan ilk kaydı döndürür.
// Kayıt bulunamazsa gorm.ErrRecordNotFound hatası döner.
func (q *NotificationQuery) First() (*models.Notification, error) {
	var notification models.Notification
	if err := q.db.First(&notification).Error; err != nil {
		return nil, err
	}
	return &notification, nil
}

// Count, oluşturulan sorguya uyan kayıt sayısını döndürür.
func (q *NotificationQuery) Count() (int64, error) {
	var count int64
	if err := q.db.Count(&count).Error; err != nil {
		return 0, err
	}
	return count, nil
}
