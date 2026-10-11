package com.pgmanagement.controller;

import com.pgmanagement.dto.HostelRequest;
import com.pgmanagement.dto.HostelResponse;
import com.pgmanagement.service.HostelService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hostels")
@RequiredArgsConstructor
public class HostelController {

    private final HostelService hostelService;

    // CREATE HOSTEL
    @PostMapping
    public ResponseEntity<HostelResponse> createHostel(
            @Valid @RequestBody HostelRequest request) {

        HostelResponse response = hostelService.createHostel(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL HOSTELS
    @GetMapping
    public ResponseEntity<List<HostelResponse>> getAllHostels() {

        List<HostelResponse> response = hostelService.getAllHostels();

        return ResponseEntity.ok(response);
    }

    // GET HOSTEL BY ID
    @GetMapping("/{id}")
    public ResponseEntity<HostelResponse> getHostelById(
            @PathVariable Long id) {

        HostelResponse response = hostelService.getHostelById(id);

        return ResponseEntity.ok(response);
    }

    // UPDATE HOSTEL
    @PutMapping("/{id}")
    public ResponseEntity<HostelResponse> updateHostel(
            @PathVariable Long id,
            @Valid @RequestBody HostelRequest request) {

        HostelResponse response = hostelService.updateHostel(id, request);

        return ResponseEntity.ok(response);
    }

    // DELETE HOSTEL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHostel(
            @PathVariable Long id) {

        hostelService.deleteHostel(id);

        return ResponseEntity.noContent().build();
    }
}