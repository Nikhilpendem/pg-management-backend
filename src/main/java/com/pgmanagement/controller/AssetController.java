package com.pgmanagement.controller;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.Asset;
import com.pgmanagement.service.AssetService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @PostMapping
    public ResponseEntity<AssetResponse> createAsset(
            @Valid @RequestBody AssetRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assetService.createAsset(request));
    }

    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAllAssets() {

        return ResponseEntity.ok(
                assetService.getAllAssets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetResponse> getAssetById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                assetService.getAssetById(id));
    }

    @GetMapping("/hostel/{hostelId}")
    public ResponseEntity<List<AssetResponse>> getByHostel(
            @PathVariable Long hostelId) {

        return ResponseEntity.ok(
                assetService.getByHostel(hostelId));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<AssetResponse>> getByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(
                assetService.getByCategory(category));
    }

    @GetMapping("/condition/{condition}")
    public ResponseEntity<List<AssetResponse>> getByCondition(
            @PathVariable Asset.AssetCondition condition) {

        return ResponseEntity.ok(
                assetService.getByCondition(condition));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetResponse> updateAsset(
            @PathVariable Long id,
            @Valid @RequestBody AssetRequest request) {

        return ResponseEntity.ok(
                assetService.updateAsset(id, request));
    }

    @PatchMapping("/{id}/condition")
    public ResponseEntity<AssetResponse> updateCondition(
            @PathVariable Long id,
            @Valid @RequestBody AssetConditionRequest request) {

        return ResponseEntity.ok(
                assetService.updateCondition(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(
            @PathVariable Long id) {

        assetService.deleteAsset(id);

        return ResponseEntity.noContent().build();
    }
}