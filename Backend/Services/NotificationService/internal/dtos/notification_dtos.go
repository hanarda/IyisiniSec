package dtos

import (
	"encoding/json"
	"time"
)

// CreateNotificationDTO, yeni bir bildirim oluşturmak için kullanılır.
// Handler (ör: Gin) bu DTO'yu request body'sinden bind eder.
// Payload, 'Type' alanına bağlı olarak herhangi bir JSON nesnesi olabilir.
type CreateNotificationDTO struct {
	Type         string      `json:"type" binding:"required"`
	TargetUserID *string     `json:"targetUserId"`               // Null olabilir (örn: admin bildirimi)
	Payload      interface{} `json:"payload" binding:"required"` // Esnek payload
}

// UpdateNotificationDTO, bir bildirimin durumunu (örn: 'read') güncellemek için kullanılır.
type UpdateNotificationDTO struct {
	// ID, genellikle URL'den (param) gelir ama DTO'da da olabilir.
	// Biz şimdilik sadece status'e odaklanalım.
	Status string `json:"status" binding:"required"`
}

// --- Çıkış (Response) DTO'ları ---

// GetNotificationByIDDTO, tek bir bildirim detayını döndürür.
type GetNotificationByIDDTO struct {
	ID           string          `json:"id"`
	Status       string          `json:"status"`
	Type         string          `json:"type"`
	TargetUserID *string         `json:"targetUserId,omitempty"` // Null ise JSON'da görünmez
	Payload      json.RawMessage `json:"payload"`                // JSONB'yi olduğu gibi aktar
	CreatedAt    time.Time       `json:"createdAt"`
}

// GetNotificationsByUserDTO, kullanıcı listesi için bir bildirim öğesini temsil eder.
type GetNotificationsByUserDTO struct {
	ID        string          `json:"id"`
	Status    string          `json:"status"`
	Type      string          `json:"type"`
	Payload   json.RawMessage `json:"payload"`
	CreatedAt time.Time       `json:"createdAt"`
}

// GetAdminNotificationsDTO, admin paneli için bir bildirim öğesini temsil eder.
// Şu an 'ByUser' ile aynı, ancak gelecekte farklılaşabilir.
type GetAdminNotificationsDTO struct {
	ID        string          `json:"id"`
	Status    string          `json:"status"`
	Type      string          `json:"type"`
	Payload   json.RawMessage `json:"payload"`
	CreatedAt time.Time       `json:"createdAt"`
}
