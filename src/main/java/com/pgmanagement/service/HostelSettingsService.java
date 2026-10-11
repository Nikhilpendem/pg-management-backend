package com.pgmanagement.service;

import com.pgmanagement.dto.SettingsRequest;
import com.pgmanagement.dto.SettingsResponse;
import com.pgmanagement.entity.Hostel;
import com.pgmanagement.entity.HostelSettings;
import com.pgmanagement.entity.Owner;
import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.repository.HostelSettingsRepository;
import com.pgmanagement.repository.OwnerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class HostelSettingsService {

        private final HostelSettingsRepository settingsRepository;
        private final HostelRepository hostelRepository;
        private final OwnerRepository ownerRepository;

        // =====================================================
        // GET CURRENT LOGGED-IN OWNER
        // =====================================================

        private Owner getCurrentOwner() {

                Authentication authentication = SecurityContextHolder
                                .getContext()
                                .getAuthentication();

                if (authentication == null ||
                                authentication.getName() == null) {

                        throw new RuntimeException(
                                        "User is not authenticated");
                }

                Long ownerId;

                try {

                        ownerId = Long.parseLong(
                                        authentication.getName());

                } catch (NumberFormatException exception) {

                        throw new RuntimeException(
                                        "Invalid owner ID in authentication");
                }

                return ownerRepository.findById(ownerId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Owner not found with id: "
                                                                + ownerId));
        }

        // =====================================================
        // GET OWNER HOSTEL
        // =====================================================

        private Hostel getOwnerHostel(Long hostelId) {

                Owner owner = getCurrentOwner();

                return hostelRepository
                                .findByIdAndOwnerId(
                                                hostelId,
                                                owner.getId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Hostel not found or does not belong to you"));
        }

        // =====================================================
        // CREATE SETTINGS
        // =====================================================

        public SettingsResponse createSettings(
                        SettingsRequest request) {

                Hostel hostel = getOwnerHostel(request.getHostelId());

                if (settingsRepository.existsByHostelId(
                                request.getHostelId())) {

                        throw new RuntimeException(
                                        "Settings already exist for this hostel");
                }

                HostelSettings settings = HostelSettings.builder()
                                .hostel(hostel)
                                .defaultRent(request.getDefaultRent())
                                .rentDueDay(request.getRentDueDay())
                                .lateFee(request.getLateFee())
                                .gracePeriodDays(
                                                request.getGracePeriodDays())
                                .paymentInstructions(
                                                request.getPaymentInstructions())
                                .notificationsEnabled(
                                                request.getNotificationsEnabled())
                                .build();

                return mapToResponse(
                                settingsRepository.save(settings));
        }

        // =====================================================
        // GET SETTINGS BY HOSTEL
        // =====================================================

        @Transactional(readOnly = true)
        public SettingsResponse getSettingsByHostel(
                        Long hostelId) {

                // Verify hostel belongs to current owner
                getOwnerHostel(hostelId);

                HostelSettings settings = settingsRepository
                                .findByHostelId(hostelId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Settings not found for hostel: "
                                                                + hostelId));

                return mapToResponse(settings);
        }

        // =====================================================
        // UPDATE SETTINGS
        // =====================================================

        public SettingsResponse updateSettings(
                        Long hostelId,
                        SettingsRequest request) {

                if (!hostelId.equals(request.getHostelId())) {

                        throw new IllegalArgumentException(
                                        "Hostel ID in path and request must match");
                }

                // Verify hostel belongs to current owner
                getOwnerHostel(hostelId);

                HostelSettings settings = settingsRepository
                                .findByHostelId(hostelId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Settings not found for hostel: "
                                                                + hostelId));

                settings.setDefaultRent(
                                request.getDefaultRent());

                settings.setRentDueDay(
                                request.getRentDueDay());

                settings.setLateFee(
                                request.getLateFee());

                settings.setGracePeriodDays(
                                request.getGracePeriodDays());

                settings.setPaymentInstructions(
                                request.getPaymentInstructions());

                settings.setNotificationsEnabled(
                                request.getNotificationsEnabled());

                return mapToResponse(
                                settingsRepository.save(settings));
        }

        // =====================================================
        // ENTITY TO RESPONSE
        // =====================================================

        private SettingsResponse mapToResponse(
                        HostelSettings settings) {

                return SettingsResponse.builder()
                                .id(settings.getId())
                                .hostelId(
                                                settings.getHostel().getId())
                                .defaultRent(
                                                settings.getDefaultRent())
                                .rentDueDay(
                                                settings.getRentDueDay())
                                .lateFee(
                                                settings.getLateFee())
                                .gracePeriodDays(
                                                settings.getGracePeriodDays())
                                .paymentInstructions(
                                                settings.getPaymentInstructions())
                                .notificationsEnabled(
                                                settings.getNotificationsEnabled())
                                .createdAt(
                                                settings.getCreatedAt())
                                .updatedAt(
                                                settings.getUpdatedAt())
                                .build();
        }
}