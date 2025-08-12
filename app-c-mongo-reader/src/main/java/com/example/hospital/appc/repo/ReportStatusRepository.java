package com.example.hospital.appc.repo;

import com.example.hospital.appc.model.ReportStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Mongo repository for report status documents.
 */
public interface ReportStatusRepository extends MongoRepository<ReportStatus, String> {
}