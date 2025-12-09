package event

// CsvProcessedEvent represents an event from the ProductService when CSV processing is complete
type CsvProcessedEvent struct {
	IsSuccess bool   `json:"isSuccess"`
	Message   string `json:"message"`
}
