package com.pgmanagement.repository;

import com.pgmanagement.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    List<Staff> findByHostelId(Long hostelId);

    List<Staff> findByHostelIdAndStatus(
            Long hostelId,
            Staff.StaffStatus status);

    List<Staff> findByStatus(Staff.StaffStatus status);

    long countByHostelIdAndStatus(
            Long hostelId,
            Staff.StaffStatus status);
}