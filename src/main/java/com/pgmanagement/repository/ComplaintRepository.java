package com.pgmanagement.repository;

import com.pgmanagement.entity.Complaint;
import com.pgmanagement.entity.Complaint.ComplaintStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {

    List<Complaint> findByHostelId(Long hostelId);

    List<Complaint> findByTenantId(Long tenantId);

    List<Complaint> findByStatus(ComplaintStatus status);

    List<Complaint> findByHostelIdAndStatus(
            Long hostelId,
            ComplaintStatus status);

    List<Complaint> findByAssignedStaffId(Long staffId);
}