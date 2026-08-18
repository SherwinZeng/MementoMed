// Package observability configures diagnostic output for clinical speech asset processing.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package observability

import (
	"errors"
	"fmt"
	"io"
	"log/slog"
	"os"
	"runtime"
	"strings"

	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
)

// StartupBanner contains verified runtime and discovery information displayed after readiness.
type StartupBanner struct {
	ApplicationName   string
	Environment       string
	Port              int
	RegisterIP        string
	HealthURL         string
	ReadinessURL      string
	NacosConsoleURL   string
	NacosGroup        string
	NacosCluster      string
	WorkerEnabled     bool
	WorkerConcurrency int
	ProviderQPS       float64
	RequestQueue      string
	OSSBucket         string
}

// NewLogger creates the process-wide structured logger with validated level and encoding.
func NewLogger(levelName, format string) (*slog.Logger, error) {
	level, err := parseLevel(levelName)
	if err != nil {
		return nil, err
	}
	options := &slog.HandlerOptions{Level: level}
	var handler slog.Handler
	switch strings.ToLower(strings.TrimSpace(format)) {
	case "text":
		handler = slog.NewTextHandler(os.Stdout, options)
	case "json":
		handler = slog.NewJSONHandler(os.Stdout, options)
	default:
		return nil, errors.New("SPEECH_GO_LOG_FORMAT must be text or json")
	}
	return slog.New(handler), nil
}

// PrintStartupBanner follows the established Memento Med service startup format.
// It is printed only after Nacos registration and readiness activation succeed.
func PrintStartupBanner(writer io.Writer, banner StartupBanner) {
	_, _ = fmt.Fprintf(writer, "%s\n----------------------------------------------------------\n\t"+
		"Memento Med Speech Go is running!\n\t"+
		"Application: \t%s\n\t"+
		"Environment: \t%s\n\t"+
		"Runtime: \t%s\n\t"+
		"Team: \t\tsherwinzeng\n\t"+
		"Email: \t\tzengxiangruiit@gmail.com\n\t"+
		"Domain: \thttps://mingmingzeng.com\n\t"+
		"Local API: \thttp://localhost:%d\n\t"+
		"External API: \thttp://%s:%d\n\t"+
		"Health: \t%s\n\t"+
		"Readiness: \t%s\n\t"+
		"Nacos Service: \t%s / %s\n\t"+
		"Nacos: \t%s\n"+
		"\tSpeech Worker: \tenabled=%t, concurrency=%d, providerQPS=%.2f\n\t"+
		"RabbitMQ Queue: \t%s\n\t"+
		"OSS Bucket: \t%s\n"+
		"----------------------------------------------------------\n"+
		"========== sherwinzeng · Memento Med Go语音服务启动成功 ==========\n",
		sharedlog.Header,
		banner.ApplicationName,
		banner.Environment,
		runtime.Version(),
		banner.Port,
		banner.RegisterIP,
		banner.Port,
		banner.HealthURL,
		banner.ReadinessURL,
		banner.NacosGroup,
		banner.NacosCluster,
		banner.NacosConsoleURL,
		banner.WorkerEnabled,
		banner.WorkerConcurrency,
		banner.ProviderQPS,
		banner.RequestQueue,
		banner.OSSBucket,
	)
}

// parseLevel translates external configuration into a slog severity threshold.
func parseLevel(levelName string) (slog.Level, error) {
	switch strings.ToLower(strings.TrimSpace(levelName)) {
	case "debug":
		return slog.LevelDebug, nil
	case "info":
		return slog.LevelInfo, nil
	case "warn", "warning":
		return slog.LevelWarn, nil
	case "error":
		return slog.LevelError, nil
	default:
		return slog.LevelInfo, errors.New("SPEECH_GO_LOG_LEVEL must be debug, info, warn, or error")
	}
}
