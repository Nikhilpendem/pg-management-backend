package com.pgmanagement.controller;

import com.pgmanagement.dto.EnhancedDashboardResponse;
import com.pgmanagement.service.EnhancedDashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class EnhancedDashboardController {

    private final EnhancedDashboardService dashboardService;

    @GetMapping("/enhanced")
    public ResponseEntity<EnhancedDashboardResponse> getDashboard(
            @RequestParam(required = false) String month) {

        YearMonth selectedMonth = month != null
                ? YearMonth.parse(month)
                : YearMonth.now();

        return ResponseEntity.ok(
                dashboardService.getDashboard(selectedMonth));
    }
}