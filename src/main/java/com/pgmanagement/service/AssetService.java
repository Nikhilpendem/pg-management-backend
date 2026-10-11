package com.pgmanagement.service;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.Asset;
import com.pgmanagement.repository.AssetRepository;

import com.pgmanagement.entity.Hostel;
import com.pgmanagement.repository.HostelRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetService {

    private final AssetRepository assetRepository;
    private final HostelRepository hostelRepository;

    public AssetResponse createAsset(
            AssetRequest request) {

        Hostel hostel = getHostel(request.hostelId());

        Asset asset = Asset.builder()
                .hostel(hostel)
                .assetName(request.assetName())
                .category(request.category())
                .quantity(request.quantity())
                .availableQuantity(request.quantity())
                .purchasePrice(request.purchasePrice())
                .condition(request.condition())
                .location(request.location())
                .notes(request.notes())
                .build();

        return mapToResponse(
                assetRepository.save(asset));
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getAllAssets() {

        return assetRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssetResponse getAssetById(Long id) {

        return mapToResponse(getAsset(id));
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getByHostel(
            Long hostelId) {

        getHostel(hostelId);

        return assetRepository.findByHostelId(hostelId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getByCategory(
            String category) {

        return assetRepository
                .findByCategoryIgnoreCase(category)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getByCondition(
            Asset.AssetCondition condition) {

        return assetRepository.findByCondition(condition)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AssetResponse updateAsset(
            Long id,
            AssetRequest request) {

        Asset asset = getAsset(id);

        if (!asset.getHostel().getId()
                .equals(request.hostelId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Asset hostel cannot be changed");
        }

        int oldQuantity = asset.getQuantity();
        int oldAvailableQuantity = asset.getAvailableQuantity();

        int occupiedQuantity = oldQuantity - oldAvailableQuantity;

        if (request.quantity() < occupiedQuantity) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity cannot be less than occupied quantity");
        }

        int newAvailableQuantity = request.quantity() - occupiedQuantity;

        asset.setAssetName(request.assetName());
        asset.setCategory(request.category());
        asset.setQuantity(request.quantity());
        asset.setAvailableQuantity(newAvailableQuantity);
        asset.setPurchasePrice(request.purchasePrice());
        asset.setCondition(request.condition());
        asset.setLocation(request.location());
        asset.setNotes(request.notes());

        return mapToResponse(
                assetRepository.save(asset));
    }

    public AssetResponse updateCondition(
            Long id,
            AssetConditionRequest request) {

        Asset asset = getAsset(id);

        asset.setCondition(request.condition());

        return mapToResponse(
                assetRepository.save(asset));
    }

    public void deleteAsset(Long id) {

        Asset asset = getAsset(id);

        assetRepository.delete(asset);
    }

    private Asset getAsset(Long id) {

        return assetRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Asset not found"));
    }

    private Hostel getHostel(Long id) {

        return hostelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hostel not found"));
    }

    private AssetResponse mapToResponse(
            Asset asset) {

        return new AssetResponse(
                asset.getId(),

                asset.getHostel().getId(),
                asset.getHostel().getName(),

                asset.getAssetName(),
                asset.getCategory(),

                asset.getQuantity(),
                asset.getAvailableQuantity(),

                asset.getPurchasePrice(),

                asset.getCondition(),

                asset.getLocation(),
                asset.getNotes(),

                asset.getCreatedAt(),
                asset.getUpdatedAt());
    }
}