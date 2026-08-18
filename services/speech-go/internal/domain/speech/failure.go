// Package speech defines stable failure semantics for medical pronunciation generation.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package speech

import (
	"errors"
	"fmt"
)

// Failure is a bounded cross-layer error classification used by RabbitMQ retry decisions.
type Failure struct {
	Code              string
	Message           string
	Retryable         bool
	ProviderRequestID string
	Cause             error
}

// Error returns the stable code and bounded diagnostic message without exposing credentials.
func (failure *Failure) Error() string {
	return fmt.Sprintf("%s: %s", failure.Code, failure.Message)
}

// Unwrap exposes the infrastructure cause for context cancellation and test assertions.
func (failure *Failure) Unwrap() error {
	return failure.Cause
}

// NewFailure creates a classified error that can safely cross application boundaries.
func NewFailure(code, message string, retryable bool, cause error) *Failure {
	return &Failure{Code: code, Message: message, Retryable: retryable, Cause: cause}
}

// WithProviderRequestID attaches Alibaba Cloud request correlation without changing retry semantics.
func (failure *Failure) WithProviderRequestID(requestID string) *Failure {
	failure.ProviderRequestID = requestID
	return failure
}

// ClassifyFailure converts unknown errors into a conservative retryable infrastructure failure.
func ClassifyFailure(err error) *Failure {
	var failure *Failure
	if errors.As(err, &failure) {
		return failure
	}
	return NewFailure("INTERNAL_PROCESSING_ERROR", "unexpected speech processing failure", true, err)
}
