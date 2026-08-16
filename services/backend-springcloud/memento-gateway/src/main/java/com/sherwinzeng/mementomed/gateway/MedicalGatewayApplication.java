package com.sherwinzeng.mementomed.gateway;

import java.net.InetAddress;
import java.net.UnknownHostException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;

/**
 * Bootstrap entrypoint for the Memento Med API gateway.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@EnableDiscoveryClient
@SpringBootApplication
public class MedicalGatewayApplication {
    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext applicationContext = SpringApplication.run(
                MedicalGatewayApplication.class, args);
        Environment env = applicationContext.getEnvironment();
        String applicationName = env.getProperty("spring.application.name", "memento-gateway");
        String port = env.getProperty("server.port", "10000");
        String ip = InetAddress.getLocalHost().getHostAddress();
        String localBaseUrl = "http://localhost:" + port;
        String externalBaseUrl = "http://" + ip + ":" + port;

        log.info("{}\n----------------------------------------------------------\n\t"
                + "Memento Med Gateway is running!\n\t"
                + "Application: \t" + applicationName + "\n\t"
                + "Team: \t\tsherwinzeng\n\t"
                + "Email: \t\tzengxiangruiit@gmail.com\n\t"
                + "Domain: \thttps://mingmingzeng.com\n\t"
                + "Local API: \t" + localBaseUrl + "\n\t"
                + "External API: \t" + externalBaseUrl + "\n\t"
                + "Identity Route: \t" + localBaseUrl + "/api/v1/identity/**\n\t"
                + "Education Route: \t" + localBaseUrl + "/api/v1/medical-education/**\n\t"
                + "Health: \t" + localBaseUrl + "/actuator/health\n\t"
                + "Nacos: \thttp://127.0.0.1:8080/index.html\n"
                + "----------------------------------------------------------\n"
                + "========== sherwinzeng · Memento Med 网关服务启动成功 ==========",
                MementoLogContext.LOG_TITLE);
    }
}
