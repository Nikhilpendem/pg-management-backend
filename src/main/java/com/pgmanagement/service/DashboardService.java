// package com.pgmanagement.service;

// import com.pgmanagement.dto.DashboardResponse;
// import com.pgmanagement.repository.HostelRepository;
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

// @Service
// @RequiredArgsConstructor
// @Transactional(readOnly = true)
// public class DashboardService {

//     private final HostelRepository hostelRepository;
//     private final RoomRepository roomRepository;
//     private final BedRepository bedRepository;
//     private final TenantRepository tenantRepository;
//     private final RentRepository rentRepository;

//     public DashboardResponse getDashboard() {

//         long totalHostels = hostelRepository.countByActiveTrue();

//         long totalRooms = roomRepository.countByActiveTrue();

//         long totalBeds = bedRepository.count();

//         long occupiedBeds = bedRepository.countByStatus(
//                 Bed.BedStatus.OCCUPIED);

//         long availableBeds = bedRepository.countByStatus(
//                 Bed.BedStatus.AVAILABLE);

//         long activeTenants = tenantRepository.countByStatus(
//                 Tenant.TenantStatus.ACTIVE);

//         BigDecimal expectedRent = rentRepository.findAll()
//                 .stream()
//                 .filter(rent -> rent.getStatus() == Rent.RentStatus.PENDING ||
//                         rent.getStatus() == Rent.RentStatus.PAID)
//                 .map(Rent::getAmount)
//                 .reduce(BigDecimal.ZERO, BigDecimal::add);

//         BigDecimal collectedRent = rentRepository.findByStatus(
//                 Rent.RentStatus.PAID)
//                 .stream()
//                 .map(Rent::getAmount)
//                 .reduce(BigDecimal.ZERO, BigDecimal::add);

//         BigDecimal pendingRent = rentRepository.findByStatus(
//                 Rent.RentStatus.PENDING)
//                 .stream()
//                 .map(Rent::getAmount)
//                 .reduce(BigDecimal.ZERO, BigDecimal::add);

//         return DashboardResponse.builder()
//                 .totalHostels(totalHostels)
//                 .totalRooms(totalRooms)
//                 .totalBeds(totalBeds)
//                 .occupiedBeds(occupiedBeds)
//                 .availableBeds(availableBeds)
//                 .activeTenants(activeTenants)
//                 .expectedRent(expectedRent)
//                 .collectedRent(collectedRent)
//                 .pendingRent(pendingRent)
//                 .build();
//     }
// }

package com.pgmanagement.service;

import com.pgmanagement.dto.DashboardResponse;
import com.pgmanagement.entity.Bed;
import com.pgmanagement.entity.Owner;
import com.pgmanagement.entity.Rent;
import com.pgmanagement.entity.Tenant;
import com.pgmanagement.repository.BedRepository;
import com.pgmanagement.repository.HostelRepository;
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
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

        private final HostelRepository hostelRepository;
        private final RoomRepository roomRepository;
        private final BedRepository bedRepository;
        private final TenantRepository tenantRepository;
        private final RentRepository rentRepository;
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

        public DashboardResponse getDashboard() {
                Owner owner = getCurrentOwner();
                Long ownerId = owner.getId();

                long totalHostels = hostelRepository.countByOwnerIdAndActiveTrue(ownerId);

                long totalRooms = roomRepository.countByHostelOwnerIdAndActiveTrue(ownerId);

                long totalBeds = bedRepository.countByRoomHostelOwnerId(ownerId);

                long occupiedBeds = bedRepository.countByStatusAndRoomHostelOwnerId(
                                Bed.BedStatus.OCCUPIED, ownerId);

                long availableBeds = bedRepository.countByStatusAndRoomHostelOwnerId(
                                Bed.BedStatus.AVAILABLE, ownerId);

                long activeTenants = tenantRepository.countByStatusAndBedRoomHostelOwnerId(
                                Tenant.TenantStatus.ACTIVE, ownerId);

                // Only this owner's rents are loaded.
                List<Rent> ownerRents = rentRepository.findAllByTenantBedRoomHostelOwnerId(ownerId);

                BigDecimal expectedRent = ownerRents.stream()
                                .filter(rent -> rent.getStatus() == Rent.RentStatus.PENDING
                                                || rent.getStatus() == Rent.RentStatus.PAID)
                                .map(Rent::getAmount)
                                .filter(amount -> amount != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal collectedRent = ownerRents.stream()
                                .filter(rent -> rent.getStatus() == Rent.RentStatus.PAID)
                                .map(Rent::getAmount)
                                .filter(amount -> amount != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal pendingRent = ownerRents.stream()
                                .filter(rent -> rent.getStatus() == Rent.RentStatus.PENDING)
                                .map(Rent::getAmount)
                                .filter(amount -> amount != null)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                return DashboardResponse.builder()
                                .totalHostels(totalHostels)
                                .totalRooms(totalRooms)
                                .totalBeds(totalBeds)
                                .occupiedBeds(occupiedBeds)
                                .availableBeds(availableBeds)
                                .activeTenants(activeTenants)
                                .expectedRent(expectedRent)
                                .collectedRent(collectedRent)
                                .pendingRent(pendingRent)
                                .build();
        }
}
