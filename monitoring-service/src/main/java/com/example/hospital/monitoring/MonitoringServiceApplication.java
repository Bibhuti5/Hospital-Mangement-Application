package com.example.hospital.monitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Monitoring service: polls the FHIR server and updates MongoDB with statuses; triggers notifications.
 */
@SpringBootApplication(scanBasePackages = {"com.example.hospital.monitoring", "com.example.hospital.common"})
@EnableScheduling
public class MonitoringServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MonitoringServiceApplication.class, args);
    }
}