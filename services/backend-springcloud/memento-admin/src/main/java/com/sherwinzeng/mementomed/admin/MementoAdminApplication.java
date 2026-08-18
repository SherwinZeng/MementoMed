package com.sherwinzeng.mementomed.admin;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;

/**
 * Bootstrap entrypoint for the Memento Med administration API service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@EnableDubbo
@EnableDiscoveryClient
@SpringBootApplication
public class MementoAdminApplication {
    /**
     * Starts the administration service and prints the standard Memento Med readiness banner.
     *
     * @param args command line arguments
     * @throws UnknownHostException when the host address cannot be resolved
     */
    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext applicationContext = SpringApplication.run(
                MementoAdminApplication.class, args);
        Environment environment = applicationContext.getEnvironment();
        String applicationName = environment.getProperty("spring.application.name", "memento-admin");
        String port = environment.getProperty("server.port", "8203");
        String localBaseUrl = "http://localhost:" + port;
        String externalBaseUrl = "http://" + InetAddress.getLocalHost().getHostAddress() + ":" + port;
        String profiles = environment.getActiveProfiles().length == 0
                ? "default"
                : String.join(",", Arrays.asList(environment.getActiveProfiles()));
        String nacosAddress = environment.getProperty("spring.cloud.nacos.server-addr", "127.0.0.1:8848");

        log.info("{}\n----------------------------------------------------------\n\t"
                        + "Memento Med Admin is running!\n\t"
                        + "Application: \t" + applicationName + "\n\t"
                        + "Environment: \t" + profiles + "\n\t"
                        + "Runtime: \tJava " + System.getProperty("java.version") + "\n\t"
                        + "Team: \t\tsherwinzeng\n\t"
                        + "Email: \t\tzengxiangruiit@gmail.com\n\t"
                        + "Domain: \thttps://mingmingzeng.com\n\t"
                        + "Local API: \t" + localBaseUrl + "\n\t"
                        + "External API: \t" + externalBaseUrl + "\n\t"
                        + "Swagger UI: \t" + localBaseUrl + "/swagger-ui.html\n\t"
                        + "OpenAPI: \t" + localBaseUrl + "/v3/api-docs\n\t"
                        + "Health: \t" + localBaseUrl + "/actuator/health\n\t"
                        + "Readiness: \t" + localBaseUrl + "/actuator/health/readiness\n\t"
                        + "Nacos: \thttp://" + nacosAddress + "/index.html\n"
                        + "----------------------------------------------------------\n"
                        + "========== sherwinzeng · Memento Med 管理服务启动成功 ==========",
                MementoLogContext.LOG_TITLE);
    }
}
