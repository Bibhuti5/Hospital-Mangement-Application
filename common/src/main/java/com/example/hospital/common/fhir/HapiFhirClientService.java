package com.example.hospital.common.fhir;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

/**
 * HAPI FHIR-based implementation of FhirClientService.
 */
@Service
public class HapiFhirClientService implements FhirClientService {

    private static final Logger log = LoggerFactory.getLogger(HapiFhirClientService.class);

    private final IGenericClient client;

    public HapiFhirClientService(@Value("${FHIR_BASE_URL:http://localhost:8080/fhir}") String fhirBaseUrl) {
        FhirContext fhirContext = FhirContext.forR4();
        this.client = fhirContext.newRestfulGenericClient(fhirBaseUrl);
    }

    /**
     * Performs create or update with retry.
     */
    @Override
    @Retryable
    public String createOrUpdate(Resource resource) {
        MethodOutcome outcome;
        if (resource.getIdElement() != null && !resource.getIdElement().isEmpty()) {
            outcome = client.update().resource(resource).execute();
        } else {
            outcome = client.create().resource(resource).execute();
        }
        IdType id = (IdType) outcome.getId();
        String idPart = id != null ? id.getIdPart() : null;
        log.info("FHIR {} {}", resource.getResourceType().name(), idPart);
        return idPart;
    }
}