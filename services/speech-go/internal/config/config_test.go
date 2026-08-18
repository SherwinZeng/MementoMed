package config

import (
	"testing"
	"time"
)

func TestLoadUsesLocalDefaults(t *testing.T) {
	clearConfigurationEnvironment(t)

	cfg, err := Load()
	if err != nil {
		t.Fatalf("Load() error = %v", err)
	}

	if cfg.Application.Name != "memento-speech" {
		t.Fatalf("Application.Name = %q, want memento-speech", cfg.Application.Name)
	}
	if cfg.HTTP.ListenAddress() != "127.0.0.1:8300" {
		t.Fatalf("HTTP.ListenAddress() = %q, want 127.0.0.1:8300", cfg.HTTP.ListenAddress())
	}
	if cfg.Nacos.RegisterIP != "127.0.0.1" {
		t.Fatalf("Nacos.RegisterIP = %q, want 127.0.0.1", cfg.Nacos.RegisterIP)
	}
	if len(cfg.Nacos.Servers) != 1 || cfg.Nacos.Servers[0].Host != "127.0.0.1" || cfg.Nacos.Servers[0].Port != 8848 {
		t.Fatalf("Nacos.Servers = %#v, want one 127.0.0.1:8848 server", cfg.Nacos.Servers)
	}
	if cfg.Nacos.Namespace != "" {
		t.Fatalf("Nacos.Namespace = %q, want public namespace", cfg.Nacos.Namespace)
	}
	if cfg.HTTP.ShutdownTimeout != 10*time.Second {
		t.Fatalf("HTTP.ShutdownTimeout = %s, want 10s", cfg.HTTP.ShutdownTimeout)
	}
	if cfg.Worker.Enabled || cfg.Worker.Concurrency != 5 || cfg.CosyVoice.RequestsPerSecond != 5 {
		t.Fatalf("worker defaults = %#v, CosyVoice QPS = %v", cfg.Worker, cfg.CosyVoice.RequestsPerSecond)
	}
}

func TestLoadRequiresAlibabaCredentialsWhenWorkerIsEnabled(t *testing.T) {
	clearConfigurationEnvironment(t)
	t.Setenv("SPEECH_WORKER_ENABLED", "true")

	_, err := Load()
	if err == nil {
		t.Fatal("Load() error = nil, want missing Alibaba Cloud credential error")
	}
}

func TestLoadRejectsInvalidServerPort(t *testing.T) {
	clearConfigurationEnvironment(t)
	t.Setenv("SPEECH_GO_SERVER_PORT", "70000")

	_, err := Load()
	if err == nil {
		t.Fatal("Load() error = nil, want invalid port error")
	}
}

func TestParseNacosServersSupportsMultipleAddressesAndDefaultPort(t *testing.T) {
	servers, err := parseNacosServers("nacos-a:8848, nacos-b")
	if err != nil {
		t.Fatalf("parseNacosServers() error = %v", err)
	}

	if len(servers) != 2 {
		t.Fatalf("len(servers) = %d, want 2", len(servers))
	}
	if servers[0] != (NacosServer{Host: "nacos-a", Port: 8848}) {
		t.Fatalf("servers[0] = %#v", servers[0])
	}
	if servers[1] != (NacosServer{Host: "nacos-b", Port: 8848}) {
		t.Fatalf("servers[1] = %#v", servers[1])
	}
}

func clearConfigurationEnvironment(t *testing.T) {
	t.Helper()
	for _, key := range []string{
		"SPEECH_GO_APPLICATION_NAME",
		"SPEECH_GO_ENVIRONMENT",
		"SPEECH_GO_SERVER_ADDRESS",
		"SPEECH_GO_SERVER_PORT",
		"SPEECH_GO_REGISTER_IP",
		"SPEECH_GO_READ_HEADER_TIMEOUT",
		"SPEECH_GO_SHUTDOWN_TIMEOUT",
		"SPEECH_GO_LOG_LEVEL",
		"SPEECH_GO_LOG_FORMAT",
		"NACOS_REGISTER_ENABLED",
		"NACOS_SERVER_ADDR",
		"NACOS_USERNAME",
		"NACOS_PASSWORD",
		"NACOS_NAMESPACE",
		"NACOS_DISCOVERY_GROUP",
		"NACOS_CLUSTER_NAME",
		"NACOS_TIMEOUT",
		"NACOS_LOG_DIR",
		"NACOS_CACHE_DIR",
		"NACOS_SDK_LOG_LEVEL",
		"NACOS_CONSOLE_URL",
		"SPEECH_WORKER_ENABLED",
		"SPEECH_WORKER_CONCURRENCY",
		"SPEECH_WORKER_PREFETCH",
		"SPEECH_WORKER_MAX_ATTEMPTS",
		"SPEECH_RABBITMQ_URL",
		"SPEECH_RABBITMQ_DOMAIN_EXCHANGE",
		"SPEECH_RABBITMQ_REQUEST_QUEUE",
		"SPEECH_RABBITMQ_RETRY_EXCHANGE",
		"SPEECH_RABBITMQ_RETRY_QUEUE",
		"SPEECH_RABBITMQ_DEAD_EXCHANGE",
		"SPEECH_RABBITMQ_DEAD_QUEUE",
		"SPEECH_RABBITMQ_RETRY_DELAY",
		"SPEECH_RABBITMQ_PUBLISH_TIMEOUT",
		"DASHSCOPE_WEBSOCKET_URL",
		"DASHSCOPE_API_KEY",
		"DASHSCOPE_WORKSPACE_ID",
		"DASHSCOPE_REQUESTS_PER_SECOND",
		"DASHSCOPE_REQUEST_BURST",
		"DASHSCOPE_TASK_TIMEOUT",
		"DASHSCOPE_MAX_AUDIO_BYTES",
		"DASHSCOPE_VOLUME",
		"DASHSCOPE_RATE",
		"DASHSCOPE_PITCH",
		"DASHSCOPE_LANGUAGE_HINT",
		"ALIYUN_OSS_REGION",
		"ALIYUN_OSS_ENDPOINT",
		"ALIYUN_OSS_BUCKET",
		"ALIYUN_ACCESS_KEY_ID",
		"ALIYUN_ACCESS_KEY_SECRET",
		"ALIYUN_SECURITY_TOKEN",
		"ALIYUN_OSS_MAX_CONNECTIONS",
	} {
		t.Setenv(key, "")
	}
}
