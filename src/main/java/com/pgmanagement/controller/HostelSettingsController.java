package com.pgmanagement.controller;

import com.pgmanagement.dto.SettingsRequest;
import com.pgmanagement.dto.SettingsResponse;
import com.pgmanagement.service.HostelSettingsService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hostel-settings")
@RequiredArgsConstructor
public class HostelSettingsController {

    private final HostelSettingsService settingsService;

    // CREATE
    @PostMapping
    public ResponseEntity<SettingsResponse> createSettings(
            @Valid @RequestBody SettingsRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(settingsService.createSettings(request));
    }

    // GET BY HOSTEL
    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<SettingsResponse> getSettings(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                settingsService.getSettingsByHostel(hostelId));
    }

    // UPDATE
    @PutMapping("/hostel/{hostelId}")
    public ResponseEntity<SettingsResponse> updateSettings(
            @PathVariable Long hostelId,
            @Valid @RequestBody SettingsRequest request) {

        return ResponseEntity.ok(
                settingsService.updateSettings(hostelId, request));
    }
}