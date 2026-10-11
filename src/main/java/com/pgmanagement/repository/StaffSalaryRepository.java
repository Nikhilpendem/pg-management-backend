package com.pgmanagement.repository;

import com.pgmanagement.entity.StaffSalary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StaffSalaryRepository
        extends JpaRepository<StaffSalary, Long> {

    boolean existsByStaffIdAndSalaryMonth(
            Long staffId,
            LocalDate salaryMonth);

    List<StaffSalary> findByStaffId(Long staffId);

    List<StaffSalary> findByStatus(
            StaffSalary.PaymentStatus status);

    List<StaffSalary> findByStaffIdAndSalaryMonthBetween(
            Long staffId,
            LocalDate start,
            LocalDate end);
}