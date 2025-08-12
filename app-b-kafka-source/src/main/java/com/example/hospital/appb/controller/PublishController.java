package com.example.hospital.appb.controller;

import com.example.hospital.common.dto.HealthcareDataDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoint to publish a DTO as a JSON message to Kafka.
 */
@RestController
@RequestMapping("/api/v1/publish")
public class PublishController {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${KAFKA_TOPIC:healthcare.data}")
    private String topic;

    public PublishController(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Publishes the DTO as JSON to the configured Kafka topic.
     */
    @PostMapping
    public ResponseEntity<String> publish(@RequestBody HealthcareDataDto dto) throws JsonProcessingException {
        String payload = objectMapper.writeValueAsString(dto);
        kafkaTemplate.send(topic, dto.getPatientId(), payload);
        return ResponseEntity.accepted().body("published");
    }
}