package com.example.hospital.appa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * App A: REST API source that ingests healthcare data and forwards to the FHIR server.
 */
@SpringBootApplication(scanBasePackages = {"com.example.hospital.appa", "com.example.hospital.common"})
public class AppARestSourceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppARestSourceApplication.class, args);
    }
}