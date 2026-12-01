package com.example.apartment.controller;

import com.example.apartment.dto.SummaryReportResponse;
import com.example.apartment.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public ResponseEntity<SummaryReportResponse> getSummary() {
        return ResponseEntity.ok(reportService.getSummary());
    }
}
