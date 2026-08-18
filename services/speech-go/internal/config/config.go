// Package config loads and validates process configuration for the clinical speech service.
//
// Clinical speech generation components consume validated configuration instead of reading
// environment variables directly, keeping provider and deployment concerns outside the domain.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package config

import (
	"errors"
	"fmt"
	"net"
	"os"
	"path/filepath"
	"runtime"
	"strconv"
	"strings"
	"time"
)

const defaultNacosPort = 8848

// Config contains the complete validated runtime configuration for one speech worker process.
type Config struct {
	Application Application
	HTTP        HTTP
	Nacos       Nacos
	Worker      Worker
	RabbitMQ    RabbitMQ
	CosyVoice   CosyVoice
	OSS         OSS
	Log         Log
}

// Worker configures bounded medical pronunciation processing.
type Worker struct {
	Enabled     bool
	Concurrency int
	Prefetch    int
	MaxAttempts int
}

// RabbitMQ configures asynchronous Java-Go speech event transport.
type RabbitMQ struct {
	URL            string
	DomainExchange string
	RequestQueue   string
	RetryExchange  string
	RetryQueue     string
	DeadExchange   string
	DeadQueue      string
	RetryDelay     time.Duration
	PublishTimeout time.Duration
}

// CosyVoice configures Alibaba Cloud WebSocket sessions and provider-side throughput.
type CosyVoice struct {
	Endpoint          string
	APIKey            string
	WorkspaceID       string
	RequestsPerSecond float64
	Burst             int
	TaskTimeout       time.Duration
	MaximumAudioBytes int64
	Volume            int
	Rate              float64
	Pitch             float64
	Language          string
}

// OSS configures immutable Alibaba Cloud medical pronunciation assets.
type OSS struct {
	Region          string
	Endpoint        string
	Bucket          string
	AccessKeyID     string
	AccessKeySecret string
	SecurityToken   string
	MaxConnections  int
}

// Application identifies the clinical speech capability in discovery and observability systems.
type Application struct {
	Name        string
	Environment string
}

// HTTP configures the infrastructure-only health server; it does not expose clinical operations.
type HTTP struct {
	Address           string
	Port              int
	ReadHeaderTimeout time.Duration
	ShutdownTimeout   time.Duration
}

// ListenAddress returns the network address used by the health server.
func (cfg HTTP) ListenAddress() string {
	return net.JoinHostPort(cfg.Address, strconv.Itoa(cfg.Port))
}

// PortText returns the configured port in display form for startup diagnostics.
func (cfg HTTP) PortText() string {
	return strconv.Itoa(cfg.Port)
}

// Nacos configures discovery of the clinical speech capability and local SDK state.
type Nacos struct {
	Enabled     bool
	Servers     []NacosServer
	Namespace   string
	Group       string
	Cluster     string
	Username    string
	Password    string
	RegisterIP  string
	Timeout     time.Duration
	LogDir      string
	CacheDir    string
	SDKLogLevel string
	ConsoleURL  string
}

// NacosServer identifies one Nacos control-plane endpoint.
type NacosServer struct {
	Host string
	Port uint64
}

// Log configures structured application logging and its minimum severity.
type Log struct {
	Level  string
	Format string
}

// Load reads environment variables, applies local defaults, and validates all runtime constraints.
func Load() (Config, error) {
	httpPort, err := intFromEnv("SPEECH_GO_SERVER_PORT", 8300)
	if err != nil {
		return Config{}, err
	}
	readHeaderTimeout, err := durationFromEnv("SPEECH_GO_READ_HEADER_TIMEOUT", 5*time.Second)
	if err != nil {
		return Config{}, err
	}
	shutdownTimeout, err := durationFromEnv("SPEECH_GO_SHUTDOWN_TIMEOUT", 10*time.Second)
	if err != nil {
		return Config{}, err
	}
	nacosEnabled, err := boolFromEnv("NACOS_REGISTER_ENABLED", true)
	if err != nil {
		return Config{}, err
	}
	nacosTimeout, err := durationFromEnv("NACOS_TIMEOUT", 5*time.Second)
	if err != nil {
		return Config{}, err
	}
	nacosServers, err := parseNacosServers(stringFromEnv("NACOS_SERVER_ADDR", "127.0.0.1:8848"))
	if err != nil {
		return Config{}, err
	}
	workerEnabled, err := boolFromEnv("SPEECH_WORKER_ENABLED", false)
	if err != nil {
		return Config{}, err
	}
	workerConcurrency, err := intFromEnv("SPEECH_WORKER_CONCURRENCY", 5)
	if err != nil {
		return Config{}, err
	}
	workerPrefetch, err := intFromEnv("SPEECH_WORKER_PREFETCH", 10)
	if err != nil {
		return Config{}, err
	}
	maxAttempts, err := intFromEnv("SPEECH_WORKER_MAX_ATTEMPTS", 5)
	if err != nil {
		return Config{}, err
	}
	retryDelay, err := durationFromEnv("SPEECH_RABBITMQ_RETRY_DELAY", 30*time.Second)
	if err != nil {
		return Config{}, err
	}
	publishTimeout, err := durationFromEnv("SPEECH_RABBITMQ_PUBLISH_TIMEOUT", 10*time.Second)
	if err != nil {
		return Config{}, err
	}
	providerQPS, err := floatFromEnv("DASHSCOPE_REQUESTS_PER_SECOND", 5)
	if err != nil {
		return Config{}, err
	}
	providerBurst, err := intFromEnv("DASHSCOPE_REQUEST_BURST", 5)
	if err != nil {
		return Config{}, err
	}
	providerTimeout, err := durationFromEnv("DASHSCOPE_TASK_TIMEOUT", 45*time.Second)
	if err != nil {
		return Config{}, err
	}
	maximumAudioBytes, err := int64FromEnv("DASHSCOPE_MAX_AUDIO_BYTES", 16*1024*1024)
	if err != nil {
		return Config{}, err
	}
	volume, err := intFromEnv("DASHSCOPE_VOLUME", 50)
	if err != nil {
		return Config{}, err
	}
	speechRate, err := floatFromEnv("DASHSCOPE_RATE", 1)
	if err != nil {
		return Config{}, err
	}
	pitch, err := floatFromEnv("DASHSCOPE_PITCH", 1)
	if err != nil {
		return Config{}, err
	}
	ossMaxConnections, err := intFromEnv("ALIYUN_OSS_MAX_CONNECTIONS", 32)
	if err != nil {
		return Config{}, err
	}

	bindAddress := stringFromEnv("SPEECH_GO_SERVER_ADDRESS", "127.0.0.1")
	registerIP, err := resolveRegisterIP(stringFromEnv("SPEECH_GO_REGISTER_IP", ""), bindAddress)
	if err != nil {
		return Config{}, err
	}
	// Keep Nacos SDK logs and cache outside the source tree. Production deployments may override
	// these paths with mounted runtime storage.
	temporaryRoot := filepath.Join(os.TempDir(), "memento-speech", "nacos")

	cfg := Config{
		Application: Application{
			Name:        stringFromEnv("SPEECH_GO_APPLICATION_NAME", "memento-speech"),
			Environment: stringFromEnv("SPEECH_GO_ENVIRONMENT", "local"),
		},
		HTTP: HTTP{
			Address:           bindAddress,
			Port:              httpPort,
			ReadHeaderTimeout: readHeaderTimeout,
			ShutdownTimeout:   shutdownTimeout,
		},
		Nacos: Nacos{
			Enabled:     nacosEnabled,
			Servers:     nacosServers,
			Namespace:   strings.TrimSpace(os.Getenv("NACOS_NAMESPACE")),
			Group:       stringFromEnv("NACOS_DISCOVERY_GROUP", "DEFAULT_GROUP"),
			Cluster:     stringFromEnv("NACOS_CLUSTER_NAME", "DEFAULT"),
			Username:    stringFromEnv("NACOS_USERNAME", "nacos"),
			Password:    stringFromEnv("NACOS_PASSWORD", "mingmingzeng"),
			RegisterIP:  registerIP,
			Timeout:     nacosTimeout,
			LogDir:      stringFromEnv("NACOS_LOG_DIR", filepath.Join(temporaryRoot, "log")),
			CacheDir:    stringFromEnv("NACOS_CACHE_DIR", filepath.Join(temporaryRoot, "cache")),
			SDKLogLevel: stringFromEnv("NACOS_SDK_LOG_LEVEL", "warn"),
			ConsoleURL:  stringFromEnv("NACOS_CONSOLE_URL", "http://127.0.0.1:8080/index.html"),
		},
		Worker: Worker{Enabled: workerEnabled, Concurrency: workerConcurrency, Prefetch: workerPrefetch, MaxAttempts: maxAttempts},
		RabbitMQ: RabbitMQ{
			URL:            stringFromEnv("SPEECH_RABBITMQ_URL", "amqp://memento_med:mingmingzeng@127.0.0.1:5672/memento-med"),
			DomainExchange: stringFromEnv("SPEECH_RABBITMQ_DOMAIN_EXCHANGE", "memento.domain.events"),
			RequestQueue:   stringFromEnv("SPEECH_RABBITMQ_REQUEST_QUEUE", "memento.speech.generation-request"),
			RetryExchange:  stringFromEnv("SPEECH_RABBITMQ_RETRY_EXCHANGE", "memento.speech.retry"),
			RetryQueue:     stringFromEnv("SPEECH_RABBITMQ_RETRY_QUEUE", "memento.speech.generation-request.retry"),
			DeadExchange:   stringFromEnv("SPEECH_RABBITMQ_DEAD_EXCHANGE", "memento.speech.dead-letter"),
			DeadQueue:      stringFromEnv("SPEECH_RABBITMQ_DEAD_QUEUE", "memento.speech.generation-request.dead"),
			RetryDelay:     retryDelay, PublishTimeout: publishTimeout,
		},
		CosyVoice: CosyVoice{
			Endpoint: stringFromEnv("DASHSCOPE_WEBSOCKET_URL", "wss://dashscope.aliyuncs.com/api-ws/v1/inference"),
			APIKey:   strings.TrimSpace(os.Getenv("DASHSCOPE_API_KEY")), WorkspaceID: strings.TrimSpace(os.Getenv("DASHSCOPE_WORKSPACE_ID")),
			RequestsPerSecond: providerQPS, Burst: providerBurst, TaskTimeout: providerTimeout,
			MaximumAudioBytes: maximumAudioBytes, Volume: volume, Rate: speechRate, Pitch: pitch,
			Language: stringFromEnv("DASHSCOPE_LANGUAGE_HINT", "en"),
		},
		OSS: OSS{
			Region:          stringFromEnv("ALIYUN_OSS_REGION", "cn-hangzhou"),
			Endpoint:        stringFromEnv("ALIYUN_OSS_ENDPOINT", "https://oss-cn-hangzhou.aliyuncs.com"),
			Bucket:          stringFromEnv("ALIYUN_OSS_BUCKET", "mingmingzeng"),
			AccessKeyID:     strings.TrimSpace(os.Getenv("ALIYUN_ACCESS_KEY_ID")),
			AccessKeySecret: strings.TrimSpace(os.Getenv("ALIYUN_ACCESS_KEY_SECRET")),
			SecurityToken:   strings.TrimSpace(os.Getenv("ALIYUN_SECURITY_TOKEN")), MaxConnections: ossMaxConnections,
		},
		Log: Log{
			Level:  stringFromEnv("SPEECH_GO_LOG_LEVEL", "info"),
			Format: stringFromEnv("SPEECH_GO_LOG_FORMAT", "text"),
		},
	}

	if err := cfg.Validate(); err != nil {
		return Config{}, err
	}
	return cfg, nil
}

// Validate prevents a speech worker from starting with an unreachable health or discovery identity.
func (cfg Config) Validate() error {
	if strings.TrimSpace(cfg.Application.Name) == "" {
		return errors.New("SPEECH_GO_APPLICATION_NAME must not be blank")
	}
	if net.ParseIP(cfg.HTTP.Address) == nil && strings.TrimSpace(cfg.HTTP.Address) != "localhost" {
		return errors.New("SPEECH_GO_SERVER_ADDRESS must be an IP address or localhost")
	}
	if cfg.HTTP.Port < 1 || cfg.HTTP.Port > 65535 {
		return errors.New("SPEECH_GO_SERVER_PORT must be between 1 and 65535")
	}
	if cfg.HTTP.ReadHeaderTimeout <= 0 {
		return errors.New("SPEECH_GO_READ_HEADER_TIMEOUT must be positive")
	}
	if cfg.HTTP.ShutdownTimeout <= 0 {
		return errors.New("SPEECH_GO_SHUTDOWN_TIMEOUT must be positive")
	}
	if cfg.Nacos.Enabled && len(cfg.Nacos.Servers) == 0 {
		return errors.New("NACOS_SERVER_ADDR must configure at least one server")
	}
	if cfg.Nacos.Timeout <= 0 {
		return errors.New("NACOS_TIMEOUT must be positive")
	}
	if cfg.Worker.Concurrency <= 0 || cfg.Worker.Prefetch < cfg.Worker.Concurrency || cfg.Worker.MaxAttempts <= 0 {
		return errors.New("speech worker concurrency, prefetch, and max attempts are invalid")
	}
	if cfg.RabbitMQ.RetryDelay <= 0 || cfg.RabbitMQ.PublishTimeout <= 0 {
		return errors.New("RabbitMQ retry delay and publish timeout must be positive")
	}
	if cfg.CosyVoice.RequestsPerSecond <= 0 || cfg.CosyVoice.Burst <= 0 || cfg.CosyVoice.TaskTimeout <= 0 || cfg.CosyVoice.MaximumAudioBytes <= 0 {
		return errors.New("CosyVoice limits and timeouts must be positive")
	}
	if cfg.CosyVoice.Volume < 0 || cfg.CosyVoice.Volume > 100 || cfg.CosyVoice.Rate < 0.5 || cfg.CosyVoice.Rate > 2 || cfg.CosyVoice.Pitch < 0.5 || cfg.CosyVoice.Pitch > 2 {
		return errors.New("CosyVoice volume, rate, and pitch are invalid")
	}
	if cfg.Worker.Enabled {
		if strings.TrimSpace(cfg.CosyVoice.APIKey) == "" {
			return errors.New("DASHSCOPE_API_KEY is required when SPEECH_WORKER_ENABLED=true")
		}
		if strings.TrimSpace(cfg.OSS.AccessKeyID) == "" || strings.TrimSpace(cfg.OSS.AccessKeySecret) == "" {
			return errors.New("Alibaba Cloud OSS credentials are required when SPEECH_WORKER_ENABLED=true")
		}
	}
	return nil
}

// GoVersion returns the runtime version without the go prefix for Nacos instance metadata.
func GoVersion() string {
	return strings.TrimPrefix(runtime.Version(), "go")
}

func stringFromEnv(key, fallback string) string {
	value := strings.TrimSpace(os.Getenv(key))
	if value == "" {
		return fallback
	}
	return value
}

func intFromEnv(key string, fallback int) (int, error) {
	raw := strings.TrimSpace(os.Getenv(key))
	if raw == "" {
		return fallback, nil
	}
	value, err := strconv.Atoi(raw)
	if err != nil {
		return 0, fmt.Errorf("%s must be an integer: %w", key, err)
	}
	return value, nil
}

func int64FromEnv(key string, fallback int64) (int64, error) {
	raw := strings.TrimSpace(os.Getenv(key))
	if raw == "" {
		return fallback, nil
	}
	value, err := strconv.ParseInt(raw, 10, 64)
	if err != nil {
		return 0, fmt.Errorf("%s must be an integer: %w", key, err)
	}
	return value, nil
}

func floatFromEnv(key string, fallback float64) (float64, error) {
	raw := strings.TrimSpace(os.Getenv(key))
	if raw == "" {
		return fallback, nil
	}
	value, err := strconv.ParseFloat(raw, 64)
	if err != nil {
		return 0, fmt.Errorf("%s must be a number: %w", key, err)
	}
	return value, nil
}

func boolFromEnv(key string, fallback bool) (bool, error) {
	raw := strings.TrimSpace(os.Getenv(key))
	if raw == "" {
		return fallback, nil
	}
	value, err := strconv.ParseBool(raw)
	if err != nil {
		return false, fmt.Errorf("%s must be true or false: %w", key, err)
	}
	return value, nil
}

func durationFromEnv(key string, fallback time.Duration) (time.Duration, error) {
	raw := strings.TrimSpace(os.Getenv(key))
	if raw == "" {
		return fallback, nil
	}
	value, err := time.ParseDuration(raw)
	if err != nil {
		return 0, fmt.Errorf("%s must be a Go duration: %w", key, err)
	}
	return value, nil
}

func parseNacosServers(raw string) ([]NacosServer, error) {
	entries := strings.Split(raw, ",")
	servers := make([]NacosServer, 0, len(entries))
	for _, entry := range entries {
		address := strings.TrimSpace(entry)
		if address == "" {
			continue
		}
		host, port, err := splitHostPort(address)
		if err != nil {
			return nil, fmt.Errorf("invalid NACOS_SERVER_ADDR entry %q: %w", address, err)
		}
		servers = append(servers, NacosServer{Host: host, Port: uint64(port)})
	}
	if len(servers) == 0 {
		return nil, errors.New("NACOS_SERVER_ADDR must configure at least one server")
	}
	return servers, nil
}

// splitHostPort accepts host:port and host-only forms, defaulting to the Nacos port when omitted.
func splitHostPort(address string) (string, int, error) {
	if !strings.Contains(address, ":") {
		return address, defaultNacosPort, nil
	}
	host, rawPort, err := net.SplitHostPort(address)
	if err != nil {
		return "", 0, err
	}
	port, err := strconv.Atoi(rawPort)
	if err != nil || port < 1 || port > 65535 {
		return "", 0, errors.New("port must be between 1 and 65535")
	}
	if strings.TrimSpace(host) == "" {
		return "", 0, errors.New("host must not be blank")
	}
	return host, port, nil
}

// resolveRegisterIP selects the address published to clinical workflow consumers through Nacos.
// Explicit configuration takes precedence over the bind address and network-interface discovery.
func resolveRegisterIP(configured, bindAddress string) (string, error) {
	if configured != "" {
		return validateRegisterIP(configured)
	}
	if parsed := net.ParseIP(bindAddress); parsed != nil && !parsed.IsUnspecified() {
		return parsed.String(), nil
	}
	return firstPrivateIP()
}

func validateRegisterIP(candidate string) (string, error) {
	parsed := net.ParseIP(strings.TrimSpace(candidate))
	if parsed == nil || parsed.IsUnspecified() {
		return "", errors.New("SPEECH_GO_REGISTER_IP must be a concrete IP address")
	}
	return parsed.String(), nil
}

func firstPrivateIP() (string, error) {
	// Exclude inactive and loopback interfaces so remote workflow consumers receive a routable address.
	interfaces, err := net.Interfaces()
	if err != nil {
		return "", fmt.Errorf("inspect network interfaces: %w", err)
	}
	for _, networkInterface := range interfaces {
		if networkInterface.Flags&net.FlagUp == 0 || networkInterface.Flags&net.FlagLoopback != 0 {
			continue
		}
		addresses, addressErr := networkInterface.Addrs()
		if addressErr != nil {
			continue
		}
		for _, address := range addresses {
			ip, _, parseErr := net.ParseCIDR(address.String())
			if parseErr == nil && ip.To4() != nil && !ip.IsLoopback() {
				return ip.String(), nil
			}
		}
	}
	return "", errors.New("cannot derive registration IP; configure SPEECH_GO_REGISTER_IP")
}
