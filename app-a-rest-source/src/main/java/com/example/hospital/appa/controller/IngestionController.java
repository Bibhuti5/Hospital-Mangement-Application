package com.example.hospital.appa.controller;

import com.example.hospital.common.dto.HealthcareDataDto;
import com.example.hospital.common.fhir.FhirClientService;
import com.example.hospital.common.fhir.FhirResourceMapper;
import jakarta.validation.Valid;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Ingestion endpoint that accepts healthcare data and creates FHIR Patient + Observation.
 */
@RestController
@RequestMapping("/api/v1/ingest")
public class IngestionController {

    private final FhirClientService fhirClientService;

    public IngestionController(FhirClientService fhirClientService) {
        this.fhirClientService = fhirClientService;
    }

    /**
     * Accepts the DTO and forwards to the FHIR server. Returns assigned resource ids.
     */
    @PostMapping
    public ResponseEntity<String> ingest(@Valid @RequestBody HealthcareDataDto dto) {
        Patient patient = FhirResourceMapper.toPatient(dto);
        String patientId = fhirClientService.createOrUpdate(patient);

        Observation obs = FhirResourceMapper.toObservation(dto, patient);
        String obsId = fhirClientService.createOrUpdate(obs);
        return ResponseEntity.accepted().body("Patient=" + patientId + ", Observation=" + obsId);
    }
}