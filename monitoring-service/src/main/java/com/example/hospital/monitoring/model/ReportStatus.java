package com.example.hospital.monitoring.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

/**
 * MongoDB document capturing the latest status of a report/observation per patient.
 */
@Data
@Document("report_status")
public class ReportStatus {
    @Id
    private String id;
    private String patientId;
    private String observationId;
    private String status;
    private Instant lastCheckedAt;
    private Map<String, Object> metadata;
}