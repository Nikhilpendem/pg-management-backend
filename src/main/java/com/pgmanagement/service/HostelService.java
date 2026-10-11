package com.pgmanagement.service;

import com.pgmanagement.dto.HostelRequest;
import com.pgmanagement.dto.HostelResponse;

import com.pgmanagement.entity.Hostel;
import com.pgmanagement.entity.Owner;

import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.repository.OwnerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HostelService {

    private final HostelRepository hostelRepository;

    private final OwnerRepository ownerRepository;

    // =====================================================
    // GET CURRENT OWNER
    // =====================================================

    private Owner getCurrentOwner() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated");
        }

        String ownerIdString = authentication.getName();

        Long ownerId;

        try {

            ownerId = Long.parseLong(ownerIdString);

        } catch (NumberFormatException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid owner identity");
        }

        return ownerRepository.findById(ownerId)

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Owner not found"));
    }

    // =====================================================
    // CREATE HOSTEL
    // =====================================================

    public HostelResponse createHostel(
            HostelRequest request) {

        Owner owner = getCurrentOwner();

        Hostel hostel = Hostel.builder()

                .name(request.getName().trim())

                .address(request.getAddress().trim())

                .city(request.getCity().trim())

                .state(request.getState().trim())

                .pincode(request.getPincode())

                .contactNumber(request.getContactNumber())

                .description(request.getDescription())

                .owner(owner)

                .active(true)

                .build();

        Hostel savedHostel = hostelRepository.save(hostel);

        return mapToResponse(savedHostel);
    }

    // =====================================================
    // GET ALL HOSTELS OF CURRENT OWNER
    // =====================================================

    @Transactional(readOnly = true)
    public List<HostelResponse> getAllHostels() {

        Owner owner = getCurrentOwner();

        return hostelRepository
                .findAllByOwnerId(owner.getId())

                .stream()

                .map(this::mapToResponse)

                .toList();
    }

    // =====================================================
    // GET HOSTEL BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public HostelResponse getHostelById(
            Long id) {

        Owner owner = getCurrentOwner();

        Hostel hostel = hostelRepository.findByIdAndOwnerId(
                id,
                owner.getId())

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hostel not found"));

        return mapToResponse(hostel);
    }

    // =====================================================
    // UPDATE HOSTEL
    // =====================================================

    public HostelResponse updateHostel(
            Long id,
            HostelRequest request) {

        Owner owner = getCurrentOwner();

        Hostel hostel = hostelRepository.findByIdAndOwnerId(
                id,
                owner.getId())

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hostel not found"));

        hostel.setName(
                request.getName().trim());

        hostel.setAddress(
                request.getAddress().trim());

        hostel.setCity(
                request.getCity().trim());

        hostel.setState(
                request.getState().trim());

        hostel.setPincode(
                request.getPincode());

        hostel.setContactNumber(
                request.getContactNumber());

        hostel.setDescription(
                request.getDescription());

        Hostel updatedHostel = hostelRepository.save(hostel);

        return mapToResponse(updatedHostel);
    }

    // =====================================================
    // DELETE HOSTEL
    // =====================================================

    public void deleteHostel(
            Long id) {

        Owner owner = getCurrentOwner();

        Hostel hostel = hostelRepository.findByIdAndOwnerId(
                id,
                owner.getId())

                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hostel not found"));

        hostelRepository.delete(hostel);
    }

    // =====================================================
    // ENTITY TO RESPONSE DTO
    // =====================================================

    private HostelResponse mapToResponse(
            Hostel hostel) {

        return HostelResponse.builder()

                .id(hostel.getId())

                .name(hostel.getName())

                .address(hostel.getAddress())

                .city(hostel.getCity())

                .state(hostel.getState())

                .pincode(hostel.getPincode())

                .contactNumber(
                        hostel.getContactNumber())

                .description(
                        hostel.getDescription())

                .active(hostel.getActive())

                .createdAt(
                        hostel.getCreatedAt())

                .updatedAt(
                        hostel.getUpdatedAt())

                .build();
    }
}