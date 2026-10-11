package com.pgmanagement.controller;

import com.pgmanagement.dto.ReportResponse;
import com.pgmanagement.service.ReportService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public ResponseEntity<ReportResponse> getSummary() {

        return ResponseEntity.ok(
                reportService.getSummary());
    }
}