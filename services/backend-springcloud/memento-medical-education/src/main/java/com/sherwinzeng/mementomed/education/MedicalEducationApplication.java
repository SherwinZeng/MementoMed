package com.sherwinzeng.mementomed.education;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class MedicalEducationApplication {
    public static void main(String[] args) {
        SpringApplication.run(MedicalEducationApplication.class, args);
    }
}
