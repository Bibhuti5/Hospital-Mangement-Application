package com.example.hospital.appc.repo;

import com.example.hospital.appc.model.ReportStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReportStatusRepository extends MongoRepository<ReportStatus, String> {
}