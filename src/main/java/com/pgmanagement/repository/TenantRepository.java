package com.pgmanagement.repository;

import com.pgmanagement.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TenantRepository
        extends JpaRepository<Tenant, Long> {

    // Existing services (AnnouncementService, RentService)
    List<Tenant> findByStatus(
            Tenant.TenantStatus status);

    // Owner-specific tenant listing
    List<Tenant> findByStatusAndBedRoomHostelOwnerId(
            Tenant.TenantStatus status,
            Long ownerId);

    // Owner-specific tenant retrieval
    Optional<Tenant> findByIdAndBedRoomHostelOwnerId(
            Long tenantId,
            Long ownerId);

    boolean existsByBedId(Long bedId);

    long countByStatus(
            Tenant.TenantStatus status);

    long countByStatusAndBedRoomHostelOwnerId(
                    Tenant.TenantStatus status,
                    Long ownerId);
}