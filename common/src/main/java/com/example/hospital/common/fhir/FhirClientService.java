package com.example.hospital.common.fhir;

import org.hl7.fhir.r4.model.Resource;

public interface FhirClientService {
    String createOrUpdate(Resource resource);
}