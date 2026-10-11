package com.pgmanagement.service;

import com.pgmanagement.entity.Bed;
import com.pgmanagement.entity.Owner;
import com.pgmanagement.entity.Tenant;

import com.pgmanagement.repository.BedRepository;
import com.pgmanagement.repository.OwnerRepository;
import com.pgmanagement.repository.TenantRepository;

import com.pgmanagement.dto.TenantRequest;
import com.pgmanagement.dto.TenantResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TenantService {

        private final TenantRepository tenantRepository;

        private final BedRepository bedRepository;

        private final OwnerRepository ownerRepository;



        // =====================================================
        // GET CURRENT LOGGED-IN OWNER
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

                try {

                        Long ownerId = Long.parseLong(ownerIdString);

                        return ownerRepository.findById(ownerId)
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.UNAUTHORIZED,
                                                        "Owner not found"));

                } catch (NumberFormatException exception) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid owner authentication");
                }
        }

        // =====================================================
        // CREATE TENANT AND ASSIGN BED
        // =====================================================

        public TenantResponse createTenant(
                        TenantRequest request) {

                Owner owner = getCurrentOwner();

                /*
                 * Find the bed only if it belongs to
                 * the logged-in owner's hostel.
                 */
                Bed bed = bedRepository
                                .findByIdAndRoomHostelOwnerId(
                                                request.getBedId(),
                                                owner.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Bed not found"));

                if (bed.getStatus() != Bed.BedStatus.AVAILABLE) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Selected bed is not available");
                }

                if (tenantRepository.existsByBedId(
                                request.getBedId())) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Bed is already assigned to a tenant");
                }

                Tenant tenant = Tenant.builder()
                                .fullName(
                                                request.getFullName().trim())
                                .phone(
                                                request.getPhone().trim())
                                .email(
                                                request.getEmail())
                                .permanentAddress(
                                                request.getPermanentAddress())
                                .emergencyContactName(
                                                request.getEmergencyContactName())
                                .emergencyContactPhone(
                                                request.getEmergencyContactPhone())
                                .joiningDate(
                                                request.getJoiningDate())
                                .status(
                                                Tenant.TenantStatus.ACTIVE)
                                .bed(bed)
                                .build();

                bed.setStatus(
                                Bed.BedStatus.OCCUPIED);

                Tenant savedTenant = tenantRepository.save(tenant);

                return mapToResponse(savedTenant);
        }

        // =====================================================
        // GET ALL ACTIVE TENANTS
        // =====================================================

        @Transactional(readOnly = true)
        public List<TenantResponse> getAllTenants() {

                Owner owner = getCurrentOwner();

                return tenantRepository
                                .findByStatusAndBedRoomHostelOwnerId(
                                                Tenant.TenantStatus.ACTIVE,
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // GET TENANT BY ID
        // =====================================================

        @Transactional(readOnly = true)
        public TenantResponse getTenantById(
                        Long id) {

                Owner owner = getCurrentOwner();

                Tenant tenant = tenantRepository
                                .findByIdAndBedRoomHostelOwnerId(
                                                id,
                                                owner.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Tenant not found"));

                return mapToResponse(tenant);
        }

        // =====================================================
        // UPDATE TENANT DETAILS
        // =====================================================

        public TenantResponse updateTenant(
                        Long id,
                        TenantRequest request) {

                Owner owner = getCurrentOwner();

                Tenant tenant = tenantRepository
                                .findByIdAndBedRoomHostelOwnerId(
                                                id,
                                                owner.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Tenant not found"));

                Bed oldBed = tenant.getBed();

                if (oldBed == null) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Tenant is not currently assigned to a bed");
                }

                // Change bed only when a different bed is selected
                if (!oldBed.getId().equals(
                                request.getBedId())) {

                        /*
                         * New bed must belong to the same
                         * logged-in owner's hostel.
                         */
                        Bed newBed = bedRepository
                                        .findByIdAndRoomHostelOwnerId(
                                                        request.getBedId(),
                                                        owner.getId())
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND,
                                                        "New bed not found"));

                        if (newBed.getStatus() != Bed.BedStatus.AVAILABLE) {

                                throw new ResponseStatusException(
                                                HttpStatus.CONFLICT,
                                                "New bed is not available");
                        }

                        if (tenantRepository.existsByBedId(
                                        request.getBedId())) {

                                throw new ResponseStatusException(
                                                HttpStatus.CONFLICT,
                                                "New bed is already assigned");
                        }

                        // Release old bed
                        oldBed.setStatus(
                                        Bed.BedStatus.AVAILABLE);

                        // Occupy new bed
                        newBed.setStatus(
                                        Bed.BedStatus.OCCUPIED);

                        tenant.setBed(newBed);
                }

                // Update tenant details
                tenant.setFullName(
                                request.getFullName().trim());

                tenant.setPhone(
                                request.getPhone().trim());

                tenant.setEmail(
                                request.getEmail());

                tenant.setPermanentAddress(
                                request.getPermanentAddress());

                tenant.setEmergencyContactName(
                                request.getEmergencyContactName());

                tenant.setEmergencyContactPhone(
                                request.getEmergencyContactPhone());

                tenant.setJoiningDate(
                                request.getJoiningDate());

                Tenant updatedTenant = tenantRepository.save(tenant);

                return mapToResponse(updatedTenant);
        }

        // =====================================================
        // REMOVE TENANT FROM BED
        // =====================================================

        public void removeTenant(Long id) {

                Owner owner = getCurrentOwner();

                Tenant tenant = tenantRepository
                                .findByIdAndBedRoomHostelOwnerId(
                                                id,
                                                owner.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Tenant not found"));

                Bed bed = tenant.getBed();

                if (bed != null) {

                        bed.setStatus(
                                        Bed.BedStatus.AVAILABLE);
                }

                tenant.setLeavingDate(
                                LocalDate.now());

                tenant.setStatus(
                                Tenant.TenantStatus.INACTIVE);

                tenant.setBed(null);

                tenantRepository.save(tenant);
        }

        // =====================================================
        // ENTITY TO RESPONSE
        // =====================================================

        private TenantResponse mapToResponse(
                        Tenant tenant) {

                Bed bed = tenant.getBed();

                return TenantResponse.builder()
                                .id(tenant.getId())
                                .fullName(tenant.getFullName())
                                .phone(tenant.getPhone())
                                .email(tenant.getEmail())
                                .permanentAddress(
                                                tenant.getPermanentAddress())
                                .emergencyContactName(
                                                tenant.getEmergencyContactName())
                                .emergencyContactPhone(
                                                tenant.getEmergencyContactPhone())
                                .joiningDate(
                                                tenant.getJoiningDate())
                                .leavingDate(
                                                tenant.getLeavingDate())
                                .status(
                                                tenant.getStatus())
                                .hostelId(
                                                bed != null
                                                                ? bed.getRoom()
                                                                                .getHostel()
                                                                                .getId()
                                                                : null)
                                .roomId(
                                                bed != null
                                                                ? bed.getRoom().getId()
                                                                : null)
                                .roomNumber(
                                                bed != null
                                                                ? bed.getRoom()
                                                                                .getRoomNumber()
                                                                : null)
                                .bedId(
                                                bed != null
                                                                ? bed.getId()
                                                                : null)
                                .bedNumber(
                                                bed != null
                                                                ? bed.getBedNumber()
                                                                : null)
                                .build();
        }
}