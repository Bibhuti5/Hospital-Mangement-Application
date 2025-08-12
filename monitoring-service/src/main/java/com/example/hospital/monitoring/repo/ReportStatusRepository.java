package com.example.hospital.monitoring.repo;

import com.example.hospital.monitoring.model.ReportStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * Mongo repository for report statuses.
 */
public interface ReportStatusRepository extends MongoRepository<ReportStatus, String> {
    List<ReportStatus> findByPatientId(String patientId);
}