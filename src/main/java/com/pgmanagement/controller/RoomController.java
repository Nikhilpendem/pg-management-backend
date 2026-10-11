package com.pgmanagement.controller;

import com.pgmanagement.dto.RoomRequest;
import com.pgmanagement.dto.RoomResponse;
import com.pgmanagement.service.RoomService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    // CREATE ROOM
    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(
            @Valid @RequestBody RoomRequest request) {

        RoomResponse response = roomService.createRoom(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL ROOMS OF A HOSTEL
    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<RoomResponse>> getRoomsByHostel(
            @PathVariable Long hostelId) {

        List<RoomResponse> response = roomService.getRoomsByHostel(hostelId);

        return ResponseEntity.ok(response);
    }

    // GET ROOM BY ID
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getRoomById(
            @PathVariable Long id) {

        RoomResponse response = roomService.getRoomById(id);

        return ResponseEntity.ok(response);
    }

    // UPDATE ROOM
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponse> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request) {

        RoomResponse response = roomService.updateRoom(id, request);

        return ResponseEntity.ok(response);
    }

    // DELETE ROOM
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(
            @PathVariable Long id) {

        roomService.deleteRoom(id);

        return ResponseEntity.noContent().build();
    }
}