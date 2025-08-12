package com.example.hospital.monitoring.service;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import com.example.hospital.monitoring.model.ReportStatus;
import com.example.hospital.monitoring.repo.ReportStatusRepository;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Observation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Periodically queries the FHIR server for recent Observations, saves statuses in MongoDB,
 * and triggers notifications when status changes are detected.
 */
@Component
public class ReportMonitoringJob {

    private static final Logger log = LoggerFactory.getLogger(ReportMonitoringJob.class);

    private final ReportStatusRepository repository;
    private final IGenericClient fhirClient;
    private final RestTemplate restTemplate;

    @Value("${NOTIFICATION_SERVICE_URL:http://notification-service:8085/api/v1/notify}")
    private String notificationServiceUrl;

    @Value("${NOTIFICATION_SERVICE_TOKEN:}")
    private String notificationServiceToken;

    public ReportMonitoringJob(ReportStatusRepository repository,
                               @Value("${FHIR_BASE_URL:http://fhir:8080/fhir}") String fhirBaseUrl) {
        this.repository = repository;
        this.fhirClient = FhirContext.forR4().newRestfulGenericClient(fhirBaseUrl);
        this.restTemplate = new RestTemplate();
    }

    /**
     * Poll task scheduled at a fixed delay.
     */
    @Scheduled(fixedDelayString = "${MONITOR_INTERVAL_MS:15000}")
    public void poll() {
        try {
            Bundle bundle = fhirClient.search().forResource(Observation.class)
                .returnBundle(Bundle.class)
                .count(20)
                .execute();

            bundle.getEntry().forEach(entry -> {
                Observation obs = (Observation) entry.getResource();
                String obsId = obs.getIdElement().getIdPart();
                String patientRef = obs.getSubject() != null ? obs.getSubject().getReference() : null;
                String patientId = patientRef != null && patientRef.contains("/") ? patientRef.split("/")[1] : null;
                String status = obs.getStatus() != null ? obs.getStatus().toCode() : "unknown";

                ReportStatus rs = repository.findById(obsId).orElseGet(ReportStatus::new);
                String oldStatus = rs.getStatus();
                rs.setId(obsId);
                rs.setPatientId(patientId);
                rs.setObservationId(obsId);
                rs.setStatus(status);
                rs.setLastCheckedAt(Instant.now());
                repository.save(rs);

                if (oldStatus != null && !oldStatus.equals(status)) {
                    triggerNotification(patientId, obsId, status);
                }
            });
        } catch (Exception e) {
            log.error("Monitoring poll failed", e);
        }
    }

    /**
     * Invokes the Notification Service with the updated status.
     */
    private void triggerNotification(String patientId, String observationId, String status) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (notificationServiceToken != null && !notificationServiceToken.isBlank()) {
                headers.setBearerAuth(notificationServiceToken);
            }
            Map<String, Object> body = new HashMap<>();
            body.put("patientId", patientId);
            body.put("observationId", observationId);
            body.put("status", status);
            restTemplate.postForEntity(notificationServiceUrl, new HttpEntity<>(body, headers), Void.class);
        } catch (RestClientException ex) {
            log.error("Failed to call notification service", ex);
        }
    }
}