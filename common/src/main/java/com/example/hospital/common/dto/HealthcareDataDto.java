package com.example.hospital.common.dto;

import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Canonical DTO representing incoming healthcare data used across services.
 * Minimal fields to generate Patient and Observation resources.
 */
@Data
public class HealthcareDataDto {
    private String patientId;
    private String patientGivenName;
    private String patientFamilyName;
    private Instant observationTimestamp;
    private String observationCode;
    private String observationDisplay;
    private String observationUnit;
    private Double observationValue;
    private String diagnosticReportStatus; // e.g., final, partial
    private String encounterId;
    private Map<String, Object> metadata;
    private List<Map<String, Object>> events;
}