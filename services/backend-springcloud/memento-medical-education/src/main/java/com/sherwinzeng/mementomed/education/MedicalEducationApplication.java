package com.sherwinzeng.mementomed.education;

import java.net.InetAddress;
import java.net.UnknownHostException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;

/**
 * Bootstrap entrypoint for the Memento Med medical education service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@EnableDiscoveryClient
@EnableScheduling
@SpringBootApplication
public class MedicalEducationApplication {
    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext applicationContext = SpringApplication.run(
            MedicalEducationApplication.class, args);
        Environment env = applicationContext.getEnvironment();
        String applicationName = env.getProperty("spring.application.name", "memento-medical-education");
        String port = env.getProperty("server.port", "8201");
        String contextPath = env.getProperty("server.servlet.context-path", "");
        String normalizedContextPath = normalizeContextPath(contextPath);
        String ip = InetAddress.getLocalHost().getHostAddress();
        String localBaseUrl = "http://localhost:" + port + normalizedContextPath;
        String externalBaseUrl = "http://" + ip + ":" + port + normalizedContextPath;
        String swaggerUiUrl = localBaseUrl
            + normalizeUrlPath(env.getProperty("springdoc.swagger-ui.path", "/swagger-ui.html"));
        String openApiUrl = localBaseUrl
            + normalizeUrlPath(env.getProperty("springdoc.api-docs.path", "/v3/api-docs"));

        log.info("{}\n----------------------------------------------------------\n\t"
            + "Memento Med Medical Education is running!\n\t"
            + "Application: \t" + applicationName + "\n\t"
            + "Team: \t\tsherwinzeng\n\t"
            + "Email: \t\tzengxiangruiit@gmail.com\n\t"
            + "Domain: \thttps://mingmingzeng.com\n\t"
            + "Local API: \t" + localBaseUrl + "\n\t"
            + "External API: \t" + externalBaseUrl + "\n\t"
            + "Swagger UI: \t" + swaggerUiUrl + "\n\t"
            + "OpenAPI: \t" + openApiUrl + "\n\t"
            + "Health: \t" + localBaseUrl + "/actuator/health\n\t"
            + "Nacos: \thttp://127.0.0.1:8080/index.html\n"
            + "----------------------------------------------------------\n"
            + "========== sherwinzeng · Memento Med 医学学习服务启动成功 ==========",
            MementoLogContext.LOG_TITLE);
    }

    private static String normalizeContextPath(String contextPath) {
        if (contextPath == null || contextPath.isBlank() || "/".equals(contextPath)) {
            return "";
        }
        return contextPath.startsWith("/") ? contextPath : "/" + contextPath;
    }

    private static String normalizeUrlPath(String path) {
        if (path == null || path.isBlank() || "/".equals(path)) {
            return "";
        }
        return path.startsWith("/") ? path : "/" + path;
    }
}
