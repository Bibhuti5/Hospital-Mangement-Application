package com.example.hospital.appc.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

/**
 * MongoDB document for report status (shared logical schema with monitoring service).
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