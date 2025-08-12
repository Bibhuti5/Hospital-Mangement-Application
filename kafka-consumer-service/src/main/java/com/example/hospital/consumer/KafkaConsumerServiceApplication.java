package com.example.hospital.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Kafka consumer service: transforms inbound Kafka messages to FHIR resources and forwards to FHIR.
 */
@SpringBootApplication(scanBasePackages = {"com.example.hospital.consumer", "com.example.hospital.common"})
public class KafkaConsumerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(KafkaConsumerServiceApplication.class, args);
    }
}