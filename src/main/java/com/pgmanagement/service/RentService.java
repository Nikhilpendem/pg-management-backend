package com.pgmanagement.service;

import com.pgmanagement.dto.PaymentRequest;
import com.pgmanagement.dto.RentGenerationResponse;
import com.pgmanagement.dto.RentRequest;
import com.pgmanagement.dto.RentResponse;

import com.pgmanagement.entity.Bed;
import com.pgmanagement.entity.HostelSettings;
import com.pgmanagement.entity.Owner;
import com.pgmanagement.entity.Rent;
import com.pgmanagement.entity.Tenant;

import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.repository.HostelSettingsRepository;
import com.pgmanagement.repository.OwnerRepository;
import com.pgmanagement.repository.RentRepository;
import com.pgmanagement.repository.TenantRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RentService {

        private final RentRepository rentRepository;
        private final TenantRepository tenantRepository;
        private final HostelSettingsRepository settingsRepository;
        private final OwnerRepository ownerRepository;
        private final HostelRepository hostelRepository;

        // =====================================================
        // CURRENT OWNER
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

                try {

                        Long ownerId = Long.parseLong(
                                        authentication.getName());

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
        // CREATE RENT
        // =====================================================

        public RentResponse createRent(
                        RentRequest request) {

                Owner owner = getCurrentOwner();

                Tenant tenant = tenantRepository
                                .findByIdAndBedRoomHostelOwnerId(
                                                request.getTenantId(),
                                                owner.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Tenant not found"));

                if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Tenant is not active");
                }

                LocalDate rentMonth = request.getRentMonth()
                                .withDayOfMonth(1);

                if (rentRepository
                                .existsByTenantIdAndRentMonth(
                                                request.getTenantId(),
                                                rentMonth)) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Rent already exists for this tenant and month");
                }

                Rent rent = Rent.builder()
                                .tenant(tenant)
                                .rentMonth(rentMonth)
                                .amount(request.getAmount())
                                .dueDate(request.getDueDate())
                                .status(Rent.RentStatus.PENDING)
                                .build();

                Rent savedRent = rentRepository.save(rent);

                return mapToResponse(savedRent);
        }

        // =====================================================
        // GET ALL RENTS
        // =====================================================

        @Transactional(readOnly = true)
        public List<RentResponse> getAllRents() {

                Owner owner = getCurrentOwner();

                return rentRepository
                                .findAllByTenantBedRoomHostelOwnerId(
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // GET TENANT RENT HISTORY
        // =====================================================

        @Transactional(readOnly = true)
        public List<RentResponse> getRentsByTenant(
                        Long tenantId) {

                Owner owner = getCurrentOwner();

                boolean tenantExists = tenantRepository
                                .findByIdAndBedRoomHostelOwnerId(
                                                tenantId,
                                                owner.getId())
                                .isPresent();

                if (!tenantExists) {

                        throw new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Tenant not found");
                }

                return rentRepository
                                .findByTenantIdAndTenantBedRoomHostelOwnerId(
                                                tenantId,
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // GET PENDING RENTS
        // =====================================================

        @Transactional(readOnly = true)
        public List<RentResponse> getPendingRents() {

                Owner owner = getCurrentOwner();

                return rentRepository
                                .findByStatusAndTenantBedRoomHostelOwnerId(
                                                Rent.RentStatus.PENDING,
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // GET RENT BY ID
        // =====================================================

        @Transactional(readOnly = true)
        public RentResponse getRentById(
                        Long id) {

                Owner owner = getCurrentOwner();

                Rent rent = findRent(
                                id,
                                owner.getId());

                return mapToResponse(rent);
        }

        // =====================================================
        // RECORD PAYMENT
        // =====================================================

        public RentResponse recordPayment(
                        Long id,
                        PaymentRequest request) {

                Owner owner = getCurrentOwner();

                Rent rent = findRent(
                                id,
                                owner.getId());

                if (rent.getStatus() == Rent.RentStatus.PAID) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Rent has already been paid");
                }

                rent.setStatus(
                                Rent.RentStatus.PAID);

                rent.setPaymentMethod(
                                request.getPaymentMethod());

                rent.setPaymentReference(
                                request.getPaymentReference());

                rent.setPaidDate(
                                LocalDate.now());

                Rent updatedRent = rentRepository.save(rent);

                return mapToResponse(updatedRent);
        }

        // =====================================================
        // GENERATE MONTHLY RENT
        // =====================================================

        public RentGenerationResponse generateMonthlyRent(
                        Long hostelId,
                        YearMonth month) {

                Owner owner = getCurrentOwner();

                // Verify hostel belongs to current owner
                hostelRepository
                                .findByIdAndOwnerId(
                                                hostelId,
                                                owner.getId())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Hostel not found"));

                HostelSettings settings = settingsRepository
                                .findByHostelId(hostelId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Settings not found for hostel"));

                List<Tenant> activeTenants = tenantRepository
                                .findByStatusAndBedRoomHostelOwnerId(
                                                Tenant.TenantStatus.ACTIVE,
                                                owner.getId())
                                .stream()
                                .filter(tenant -> tenant.getBed() != null &&
                                                tenant.getBed()
                                                                .getRoom()
                                                                .getHostel()
                                                                .getId()
                                                                .equals(hostelId))
                                .toList();

                int generated = 0;
                int skipped = 0;

                LocalDate rentMonth = month.atDay(1);

                int dueDay = Math.min(
                                settings.getRentDueDay(),
                                month.lengthOfMonth());

                LocalDate dueDate = month.atDay(dueDay);

                for (Tenant tenant : activeTenants) {

                        boolean alreadyExists = rentRepository
                                        .existsByTenantIdAndRentMonth(
                                                        tenant.getId(),
                                                        rentMonth);

                        if (alreadyExists) {

                                skipped++;
                                continue;
                        }

                        Rent rent = Rent.builder()
                                        .tenant(tenant)
                                        .rentMonth(rentMonth)
                                        .amount(settings.getDefaultRent())
                                        .dueDate(dueDate)
                                        .status(Rent.RentStatus.PENDING)
                                        .build();

                        rentRepository.save(rent);

                        generated++;
                }

                return RentGenerationResponse.builder()
                                .hostelId(hostelId)
                                .month(month.toString())
                                .totalActiveTenants(activeTenants.size())
                                .rentsGenerated(generated)
                                .rentsSkipped(skipped)
                                .message("Monthly rent generation completed")
                                .build();
        }

        // =====================================================
        // GET OVERDUE RENTS
        // =====================================================

        @Transactional(readOnly = true)
        public List<RentResponse> getOverdueRents() {

                Owner owner = getCurrentOwner();

                return rentRepository
                                .findByStatusAndTenantBedRoomHostelOwnerId(
                                                Rent.RentStatus.OVERDUE,
                                                owner.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =====================================================
        // FIND RENT WITH OWNER VALIDATION
        // =====================================================

        private Rent findRent(
                        Long rentId,
                        Long ownerId) {

                return rentRepository
                                .findByIdAndTenantBedRoomHostelOwnerId(
                                                rentId,
                                                ownerId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Rent not found"));
        }

        // =====================================================
        // MAP ENTITY TO RESPONSE
        // =====================================================

        private RentResponse mapToResponse(
                        Rent rent) {

                Tenant tenant = rent.getTenant();
                Bed bed = tenant.getBed();

                return RentResponse.builder()
                                .id(rent.getId())
                                .tenantId(tenant.getId())
                                .tenantName(tenant.getFullName())
                                .roomNumber(
                                                bed != null
                                                                ? bed.getRoom().getRoomNumber()
                                                                : null)
                                .bedNumber(
                                                bed != null
                                                                ? bed.getBedNumber()
                                                                : null)
                                .rentMonth(rent.getRentMonth())
                                .amount(rent.getAmount())
                                .dueDate(rent.getDueDate())
                                .status(rent.getStatus())
                                .paymentMethod(rent.getPaymentMethod())
                                .paidDate(rent.getPaidDate())
                                .paymentReference(
                                                rent.getPaymentReference())
                                .build();
        }
}