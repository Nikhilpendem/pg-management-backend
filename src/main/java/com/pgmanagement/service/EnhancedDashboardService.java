// package com.pgmanagement.service;

// import com.pgmanagement.dto.EnhancedDashboardResponse;
// import com.pgmanagement.entity.Expense;
// import com.pgmanagement.repository.ExpenseRepository;
// import com.pgmanagement.repository.HostelRepository;
// import com.pgmanagement.entity.MaintenanceRequest;
// import com.pgmanagement.repository.MaintenanceRepository;
// import com.pgmanagement.entity.Rent;
// import com.pgmanagement.repository.RentRepository;
// import com.pgmanagement.entity.Bed;
// import com.pgmanagement.repository.BedRepository;
// import com.pgmanagement.repository.RoomRepository;
// import com.pgmanagement.entity.Tenant;
// import com.pgmanagement.repository.TenantRepository;

// import lombok.RequiredArgsConstructor;

// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.math.BigDecimal;
// import java.time.LocalDate;
// import java.time.YearMonth;
// import java.util.List;

// @Service
// @RequiredArgsConstructor
// @Transactional(readOnly = true)
// public class EnhancedDashboardService {

//     private final HostelRepository hostelRepository;
//     private final RoomRepository roomRepository;
//     private final BedRepository bedRepository;
//     private final TenantRepository tenantRepository;
//     private final RentRepository rentRepository;
//     private final ExpenseRepository expenseRepository;
//     private final MaintenanceRepository maintenanceRepository;

//     public EnhancedDashboardResponse getDashboard(
//             YearMonth month) {

//         LocalDate startDate = month.atDay(1);
//         LocalDate endDate = month.atEndOfMonth();

//         long totalHostels = hostelRepository.countByActiveTrue();

//         long totalRooms = roomRepository.countByActiveTrue();

//         long totalBeds = bedRepository.count();

//         long occupiedBeds = bedRepository.countByStatus(
//                 Bed.BedStatus.OCCUPIED);

//         long availableBeds = bedRepository.countByStatus(
//                 Bed.BedStatus.AVAILABLE);

//         long activeTenants = tenantRepository.countByStatus(
//                 Tenant.TenantStatus.ACTIVE);

//         double occupancyPercentage = totalBeds > 0
//                 ? (occupiedBeds * 100.0) / totalBeds
//                 : 0.0;

//         List<Rent> monthlyRents = rentRepository.findAll()
//                 .stream()
//                 .filter(rent -> rent.getRentMonth() != null
//                         &&
//                         !rent.getRentMonth().isBefore(startDate)
//                         &&
//                         !rent.getRentMonth().isAfter(endDate))
//                 .toList();

//         BigDecimal expectedRent = monthlyRents.stream()
//                 .map(Rent::getAmount)
//                 .reduce(
//                         BigDecimal.ZERO,
//                         BigDecimal::add);

//         BigDecimal collectedRent = monthlyRents.stream()
//                 .filter(rent -> rent.getStatus() == Rent.RentStatus.PAID)
//                 .map(Rent::getAmount)
//                 .reduce(
//                         BigDecimal.ZERO,
//                         BigDecimal::add);

//         BigDecimal pendingRent = monthlyRents.stream()
//                 .filter(rent -> rent.getStatus() == Rent.RentStatus.PENDING)
//                 .map(Rent::getAmount)
//                 .reduce(
//                         BigDecimal.ZERO,
//                         BigDecimal::add);

//         BigDecimal totalExpenses = expenseRepository.findAll()
//                 .stream()
//                 .filter(expense -> expense.getExpenseDate() != null
//                         &&
//                         !expense.getExpenseDate()
//                                 .isBefore(startDate)
//                         &&
//                         !expense.getExpenseDate()
//                                 .isAfter(endDate))
//                 .map(Expense::getAmount)
//                 .reduce(
//                         BigDecimal.ZERO,
//                         BigDecimal::add);

//         BigDecimal netIncome = collectedRent.subtract(totalExpenses);

//         List<MaintenanceRequest> requests = maintenanceRepository.findAll();

//         long pendingMaintenance = requests.stream()
//                 .filter(request -> request.getStatus() == MaintenanceRequest.RequestStatus.PENDING)
//                 .count();

//         long inProgressMaintenance = requests.stream()
//                 .filter(request -> request.getStatus() == MaintenanceRequest.RequestStatus.IN_PROGRESS)
//                 .count();

//         long resolvedMaintenance = requests.stream()
//                 .filter(request -> request.getStatus() == MaintenanceRequest.RequestStatus.RESOLVED)
//                 .count();

//         return new EnhancedDashboardResponse(
//                 totalHostels,
//                 totalRooms,
//                 totalBeds,
//                 occupiedBeds,
//                 availableBeds,
//                 activeTenants,
//                 occupancyPercentage,
//                 expectedRent,
//                 collectedRent,
//                 pendingRent,
//                 totalExpenses,
//                 netIncome,
//                 pendingMaintenance,
//                 inProgressMaintenance,
//                 resolvedMaintenance);
//     }
// }

package com.pgmanagement.service;

import com.pgmanagement.dto.EnhancedDashboardResponse;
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

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnhancedDashboardService {

        private final HostelRepository hostelRepository;
        private final RoomRepository roomRepository;
        private final BedRepository bedRepository;
        private final TenantRepository tenantRepository;
        private final RentRepository rentRepository;
        private final ExpenseRepository expenseRepository;
        private final MaintenanceRepository maintenanceRepository;
        private final OwnerRepository ownerRepository;

        private Owner getCurrentOwner() {
                Authentication authentication = SecurityContextHolder
                                .getContext()
                                .getAuthentication();

                if (authentication == null
                                || !authentication.isAuthenticated()) {
                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "User is not authenticated");
                }

                try {
                        Long ownerId = Long.parseLong(authentication.getName());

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

        public EnhancedDashboardResponse getDashboard(YearMonth month) {
                Owner owner = getCurrentOwner();
                Long ownerId = owner.getId();

                LocalDate startDate = month.atDay(1);
                LocalDate endDate = month.atEndOfMonth();

                long totalHostels = hostelRepository.countByOwnerIdAndActiveTrue(ownerId);

                long totalRooms = roomRepository.countByHostelOwnerIdAndActiveTrue(ownerId);

                long totalBeds = bedRepository.countByRoomHostelOwnerId(ownerId);

                long occupiedBeds = bedRepository.countByStatusAndRoomHostelOwnerId(
                                Bed.BedStatus.OCCUPIED, ownerId);

                long availableBeds = bedRepository.countByStatusAndRoomHostelOwnerId(
                                Bed.BedStatus.AVAILABLE, ownerId);

                long activeTenants = tenantRepository.countByStatusAndBedRoomHostelOwnerId(
                                Tenant.TenantStatus.ACTIVE, ownerId);

                double occupancyPercentage = totalBeds > 0
                                ? (occupiedBeds * 100.0) / totalBeds
                                : 0.0;

                // Restrict rent records to the authenticated owner first.
                List<Rent> monthlyRents = rentRepository.findAllByTenantBedRoomHostelOwnerId(ownerId)
                                .stream()
                                .filter(rent -> rent.getRentMonth() != null
                                                && !rent.getRentMonth().isBefore(startDate)
                                                && !rent.getRentMonth().isAfter(endDate))
                                .toList();

                BigDecimal expectedRent = monthlyRents.stream()
                                .map(Rent::getAmount)
                                .filter(amount -> amount != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal collectedRent = monthlyRents.stream()
                                .filter(rent -> rent.getStatus() == Rent.RentStatus.PAID)
                                .map(Rent::getAmount)
                                .filter(amount -> amount != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal pendingRent = monthlyRents.stream()
                                .filter(rent -> rent.getStatus() == Rent.RentStatus.PENDING)
                                .map(Rent::getAmount)
                                .filter(amount -> amount != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Fetch expenses using the existing owner-scoped repository method.
                List<Expense> monthlyExpenses = expenseRepository.findByExpenseDateBetweenAndHostelOwnerId(
                                startDate, endDate, ownerId);

                BigDecimal totalExpenses = monthlyExpenses.stream()
                                .map(Expense::getAmount)
                                .filter(amount -> amount != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal netIncome = collectedRent.subtract(totalExpenses);

                // Count maintenance requests belonging to this owner only.
                long pendingMaintenance = maintenanceRepository.countByStatusAndHostelOwnerId(
                                MaintenanceRequest.RequestStatus.PENDING, ownerId);

                long inProgressMaintenance = maintenanceRepository.countByStatusAndHostelOwnerId(
                                MaintenanceRequest.RequestStatus.IN_PROGRESS, ownerId);

                long resolvedMaintenance = maintenanceRepository.countByStatusAndHostelOwnerId(
                                MaintenanceRequest.RequestStatus.RESOLVED, ownerId);

                return new EnhancedDashboardResponse(
                                totalHostels,
                                totalRooms,
                                totalBeds,
                                occupiedBeds,
                                availableBeds,
                                activeTenants,
                                occupancyPercentage,
                                expectedRent,
                                collectedRent,
                                pendingRent,
                                totalExpenses,
                                netIncome,
                                pendingMaintenance,
                                inProgressMaintenance,
                                resolvedMaintenance);
        }
}
