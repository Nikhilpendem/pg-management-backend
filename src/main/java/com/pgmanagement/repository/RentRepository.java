package com.pgmanagement.repository;

import com.pgmanagement.entity.Rent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RentRepository
        extends JpaRepository<Rent, Long> {

    boolean existsByTenantIdAndRentMonth(
            Long tenantId,
            LocalDate rentMonth);

    // Existing compatibility methods
    List<Rent> findByTenantId(Long tenantId);

    List<Rent> findByStatus(
            Rent.RentStatus status);

    // Correct status type
    long countByStatus(
            Rent.RentStatus status);

    // Owner-specific methods
    List<Rent> findAllByTenantBedRoomHostelOwnerId(
            Long ownerId);

    Optional<Rent> findByIdAndTenantBedRoomHostelOwnerId(
            Long rentId,
            Long ownerId);

    List<Rent> findByTenantIdAndTenantBedRoomHostelOwnerId(
            Long tenantId,
            Long ownerId);

    List<Rent> findByStatusAndTenantBedRoomHostelOwnerId(
            Rent.RentStatus status,
            Long ownerId);

    boolean existsByTenantIdAndRentMonthAndTenantBedRoomHostelOwnerId(
            Long tenantId,
            LocalDate rentMonth,
            Long ownerId);
}