package com.pgmanagement.repository;

import com.pgmanagement.entity.MaintenanceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceRepository
        extends JpaRepository<MaintenanceRequest, Long> {

    List<MaintenanceRequest> findByHostelId(Long hostelId);

    List<MaintenanceRequest> findByTenantId(Long tenantId);

    List<MaintenanceRequest> findByStatus(
            MaintenanceRequest.RequestStatus status);

    List<MaintenanceRequest> findByHostelIdAndStatus(
            Long hostelId,
            MaintenanceRequest.RequestStatus status);

    List<MaintenanceRequest> findByAssignedStaffId(Long staffId);

    List<MaintenanceRequest> findAll();

    long countByStatusAndHostelOwnerId(
                    MaintenanceRequest.RequestStatus status,
                    Long ownerId);
}