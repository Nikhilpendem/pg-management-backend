package com.pgmanagement.repository;

import com.pgmanagement.entity.UtilityBill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UtilityBillRepository
        extends JpaRepository<UtilityBill, Long> {

    List<UtilityBill> findByHostelId(Long hostelId);

    List<UtilityBill> findByUtilityType(
            UtilityBill.UtilityType utilityType);

    List<UtilityBill> findByHostelIdAndStatus(
            Long hostelId,
            UtilityBill.PaymentStatus status);

    List<UtilityBill> findByStatus(
            UtilityBill.PaymentStatus status);
}