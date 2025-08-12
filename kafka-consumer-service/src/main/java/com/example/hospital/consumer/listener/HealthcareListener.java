package com.example.hospital.consumer.listener;

import com.example.hospital.common.dto.HealthcareDataDto;
import com.example.hospital.common.fhir.FhirClientService;
import com.example.hospital.common.fhir.FhirResourceMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes JSON DTOs from Kafka, maps to FHIR resources, and forwards to FHIR server.
 */
@Component
public class HealthcareListener {

    private static final Logger log = LoggerFactory.getLogger(HealthcareListener.class);
    private final ObjectMapper objectMapper;
    private final FhirClientService fhirClientService;

    public HealthcareListener(ObjectMapper objectMapper, FhirClientService fhirClientService) {
        this.objectMapper = objectMapper;
        this.fhirClientService = fhirClientService;
    }

    /**
     * Kafka listener entrypoint.
     */
    @KafkaListener(topics = "${KAFKA_TOPIC:healthcare.data}", groupId = "${KAFKA_GROUP_ID:healthcare-consumer}")
    public void onMessage(String message) throws Exception {
        HealthcareDataDto dto = objectMapper.readValue(message, HealthcareDataDto.class);
        Patient patient = FhirResourceMapper.toPatient(dto);
        String patientId = fhirClientService.createOrUpdate(patient);
        Observation observation = FhirResourceMapper.toObservation(dto, patient);
        String obsId = fhirClientService.createOrUpdate(observation);
        log.info("Processed message Patient={}, Observation={} ", patientId, obsId);
    }
}