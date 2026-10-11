package com.pgmanagement.service;

import com.pgmanagement.dto.ReportResponse;
import com.pgmanagement.entity.Bed;
import com.pgmanagement.entity.Expense;
import com.pgmanagement.entity.MaintenanceRequest;
import com.pgmanagement.entity.Owner;
import com.pgmanagement.entity.Rent;
import com.pgmanagement.entity.Tenant;

import com.pgmanagement.repository.BedRepository;
import com.pgmanagement.repository.ExpenseRepository;
import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.repository.MaintenanceRepository;
import com.pgmanagement.repository.OwnerRepository;
import com.pgmanagement.repository.RentRepository;
import com.pgmanagement.repository.RoomRepository;
import com.pgmanagement.repository.TenantRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

        private final HostelRepository hostelRepository;
        private final RoomRepository roomRepository;
        private final BedRepository bedRepository;
        private final TenantRepository tenantRepository;
        private final RentRepository rentRepository;
        private final ExpenseRepository expenseRepository;
        private final MaintenanceRepository maintenanceRepository;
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
        // GET REPORT SUMMARY
        // =====================================================

        public ReportResponse getSummary() {

                Owner owner = getCurrentOwner();

                Long ownerId = owner.getId();

                // =================================================
                // HOSTELS
                // =================================================

                long totalHostels = hostelRepository.countByOwnerIdAndActiveTrue(
                                ownerId);

                // =================================================
                // ROOMS
                // =================================================

                long totalRooms = roomRepository.countByHostelOwnerIdAndActiveTrue(
                                ownerId);

                // =================================================
                // BEDS
                // =================================================

                long totalBeds = bedRepository.countByRoomHostelOwnerId(
                                ownerId);

                long occupiedBeds = bedRepository.countByStatusAndRoomHostelOwnerId(
                                Bed.BedStatus.OCCUPIED,
                                ownerId);

                long availableBeds = bedRepository.countByStatusAndRoomHostelOwnerId(
                                Bed.BedStatus.AVAILABLE,
                                ownerId);

                // =================================================
                // TENANTS
                // =================================================

                long activeTenants = tenantRepository
                                .countByStatusAndBedRoomHostelOwnerId(
                                                Tenant.TenantStatus.ACTIVE,
                                                ownerId);

                // =================================================
                // RENTS
                // =================================================

                List<Rent> ownerRents = rentRepository
                                .findAllByTenantBedRoomHostelOwnerId(
                                                ownerId);

                BigDecimal expectedRent = ownerRents.stream()
                                .map(Rent::getAmount)
                                .reduce(
                                                BigDecimal.ZERO,
                                                BigDecimal::add);

                BigDecimal collectedRent = ownerRents.stream()
                                .filter(rent -> rent.getStatus() == Rent.RentStatus.PAID)
                                .map(Rent::getAmount)
                                .reduce(
                                                BigDecimal.ZERO,
                                                BigDecimal::add);

                BigDecimal pendingRent = ownerRents.stream()
                                .filter(rent -> rent.getStatus() == Rent.RentStatus.PENDING)
                                .map(Rent::getAmount)
                                .reduce(
                                                BigDecimal.ZERO,
                                                BigDecimal::add);

                // =================================================
                // EXPENSES
                // =================================================

                List<Expense> ownerExpenses = expenseRepository
                                .findAllByHostelOwnerId(ownerId);

                BigDecimal totalExpenses = ownerExpenses.stream()
                                .map(Expense::getAmount)
                                .reduce(
                                                BigDecimal.ZERO,
                                                BigDecimal::add);

                // =================================================
                // MAINTENANCE
                // =================================================

                long pendingMaintenance = maintenanceRepository
                                .countByStatusAndHostelOwnerId(
                                                MaintenanceRequest.RequestStatus.PENDING,
                                                ownerId);

                long inProgressMaintenance = maintenanceRepository
                                .countByStatusAndHostelOwnerId(
                                                MaintenanceRequest.RequestStatus.IN_PROGRESS,
                                                ownerId);

                long resolvedMaintenance = maintenanceRepository
                                .countByStatusAndHostelOwnerId(
                                                MaintenanceRequest.RequestStatus.RESOLVED,
                                                ownerId);

                // =================================================
                // RESPONSE
                // =================================================

                return new ReportResponse(

                                totalHostels,

                                totalRooms,

                                totalBeds,

                                occupiedBeds,

                                availableBeds,

                                activeTenants,

                                expectedRent,

                                collectedRent,

                                pendingRent,

                                totalExpenses,

                                pendingMaintenance,

                                inProgressMaintenance,

                                resolvedMaintenance);
        }
}