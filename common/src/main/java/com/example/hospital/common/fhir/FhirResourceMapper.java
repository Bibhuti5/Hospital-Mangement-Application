package com.example.hospital.common.fhir;

import ca.uhn.fhir.context.FhirContext;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.DateTimeType;
import com.example.hospital.common.dto.HealthcareDataDto;

import java.time.ZoneOffset;
import java.util.UUID;

/**
 * Maps the platform DTOs to FHIR R4 resources.
 */
public class FhirResourceMapper {

    private static final FhirContext fhirContext = FhirContext.forR4();

    /**
     * Creates or updates a FHIR Patient based on the DTO.
     */
    public static Patient toPatient(HealthcareDataDto dto) {
        Patient patient = new Patient();
        if (dto.getPatientId() != null) {
            patient.setId(dto.getPatientId());
        } else {
            patient.setId(UUID.randomUUID().toString());
        }
        patient.addIdentifier().setSystem("urn:example:mrn").setValue(patient.getId());
        patient.addName().setFamily(dto.getPatientFamilyName()).addGiven(dto.getPatientGivenName());
        return patient;
    }

    /**
     * Builds a FHIR Observation with valueQuantity and effectiveDateTime.
     */
    public static Observation toObservation(HealthcareDataDto dto, Patient patient) {
        Observation observation = new Observation();
        observation.setStatus(Observation.ObservationStatus.FINAL);
        observation.getCode().addCoding()
            .setSystem("http://loinc.org")
            .setCode(dto.getObservationCode())
            .setDisplay(dto.getObservationDisplay());
        observation.setSubject(new Reference("Patient/" + patient.getIdElement().getIdPart()));
        if (dto.getObservationTimestamp() != null) {
            observation.setEffective(new DateTimeType(java.util.Date.from(dto.getObservationTimestamp().atZone(ZoneOffset.UTC).toInstant())));
        }
        if (dto.getObservationValue() != null) {
            Quantity quantity = new Quantity();
            quantity.setValue(dto.getObservationValue());
            quantity.setUnit(dto.getObservationUnit());
            observation.setValue(quantity);
        }
        return observation;
    }

    /**
     * Encodes a FHIR resource as JSON string.
     */
    public static String encodeResource(org.hl7.fhir.r4.model.Resource resource) {
        return fhirContext.newJsonParser().encodeResourceToString(resource);
    }
}