package com.example.hospital.common.fhir;

import org.hl7.fhir.r4.model.Resource;

/**
 * Abstraction for creating or updating FHIR resources on a remote FHIR server.
 */
public interface FhirClientService {
    /**
     * Creates or updates the resource and returns the assigned resource id.
     */
    String createOrUpdate(Resource resource);
}