package com.sherwinzeng.mementomed.education;

import java.net.InetAddress;
import java.net.UnknownHostException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

@Slf4j
@EnableDiscoveryClient
@SpringBootApplication
public class MedicalEducationApplication {
    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext applicationContext = SpringApplication.run(MedicalEducationApplication.class, args);
        Environment env = applicationContext.getEnvironment();
        String applicationName = env.getProperty("spring.application.name", "memento-medical-education");
        String port = env.getProperty("server.port", "8201");
        String contextPath = env.getProperty("server.servlet.context-path", "");
        String normalizedContextPath = normalizeContextPath(contextPath);
        String ip = InetAddress.getLocalHost().getHostAddress();

        log.info("\n----------------------------------------------------------\n\t"
                + "Memento Med Medical Education is running!\n\t"
                + "Application: \t" + applicationName + "\n\t"
                + "Team: \t\t杨铭 & 曾祥瑞\n\t"
                + "Domain: \thttps://mingmingzeng.com\n\t"
                + "Local: \t\thttp://localhost:" + port + normalizedContextPath + "\n\t"
                + "External: \thttp://" + ip + ":" + port + normalizedContextPath + "\n\t"
                + "Health: \thttp://localhost:" + port + normalizedContextPath + "/actuator/health\n\t"
                + "Nacos: \thttp://127.0.0.1:8080/index.html\n"
                + "----------------------------------------------------------\n"
                + "========== 杨铭曾祥瑞 · Memento Med 医学学习服务启动成功 ==========");
    }

    private static String normalizeContextPath(String contextPath) {
        if (contextPath == null || contextPath.isBlank() || "/".equals(contextPath)) {
            return "";
        }
        return contextPath.startsWith("/") ? contextPath : "/" + contextPath;
    }
}
