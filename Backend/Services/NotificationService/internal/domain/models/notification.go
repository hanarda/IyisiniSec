package models

import "encoding/json"

type Notification struct {
	ID           string          `gorm:"primaryKey;type:uuid;default:gen_random_uuid()"`
	Status       string          `gorm:"type:varchar(50)"`
	Type         string          `gorm:"type:varchar(100)"`
	TargetUserID *string         `gorm:"type:uuid"`
	Payload      json.RawMessage `gorm:"type:jsonb"` // PostgreSQL JSONB
	CreatedAt    int64
}

// type='ADMIN_PENDING_APPROVAL' ise payload'un içi
type AdminPendingPayload struct {
	Message     string `json:"message"`
	ProductID   string `json:"productId"`
	SubmitterID string `json:"submitterId"`
}

// type='USER_THANKYOU' ise payload'un içi
type UserThankYouPayload struct {
	Message   string `json:"message"`
	ProductID string `json:"productId"`
	UserId    string `json:"userId"`
}
