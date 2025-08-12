package com.example.hospital.appc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * App C: MongoDB reader exposing report status summaries for dashboards.
 */
@SpringBootApplication(scanBasePackages = {"com.example.hospital.appc", "com.example.hospital.common"})
public class AppCMongoReaderApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppCMongoReaderApplication.class, args);
    }
}