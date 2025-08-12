package com.example.hospital.appc.controller;

import com.example.hospital.appc.model.ReportStatus;
import com.example.hospital.appc.repo.ReportStatusRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportStatusRepository repository;

    public ReportController(ReportStatusRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ReportStatus> list() {
        return repository.findAll();
    }
}