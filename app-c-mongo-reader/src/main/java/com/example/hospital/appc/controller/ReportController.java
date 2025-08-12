package com.example.hospital.appc.controller;

import com.example.hospital.appc.model.ReportStatus;
import com.example.hospital.appc.repo.ReportStatusRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes report statuses for dashboards and analytics.
 */
@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportStatusRepository repository;

    public ReportController(ReportStatusRepository repository) {
        this.repository = repository;
    }

    /**
     * Lists all report statuses (for demo purposes).
     */
    @GetMapping
    public List<ReportStatus> list() {
        return repository.findAll();
    }
}