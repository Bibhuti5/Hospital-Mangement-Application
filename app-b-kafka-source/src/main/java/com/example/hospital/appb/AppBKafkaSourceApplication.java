package com.example.hospital.appb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.example.hospital.appb", "com.example.hospital.common"})
public class AppBKafkaSourceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppBKafkaSourceApplication.class, args);
    }
}