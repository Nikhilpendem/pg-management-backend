package com.pgmanagement.controller;

import com.pgmanagement.dto.AnnouncementRequest;
import com.pgmanagement.dto.AnnouncementResponse;
import com.pgmanagement.service.AnnouncementService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @PostMapping
    public ResponseEntity<AnnouncementResponse> createAnnouncement(
            @Valid @RequestBody AnnouncementRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        announcementService.createAnnouncement(request));
    }

    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<AnnouncementResponse>> getByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                announcementService.getByHostel(hostelId));
    }
}