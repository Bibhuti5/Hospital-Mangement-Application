package com.example.hospital.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Notification service: receives status change events and dispatches emails.
 */
@SpringBootApplication(scanBasePackages = {"com.example.hospital.notification", "com.example.hospital.common"})
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}