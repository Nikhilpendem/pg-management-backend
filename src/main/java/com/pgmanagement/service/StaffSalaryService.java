package com.pgmanagement.service;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.StaffSalary;
import com.pgmanagement.repository.StaffSalaryRepository;
import com.pgmanagement.entity.Staff;
import com.pgmanagement.repository.StaffRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StaffSalaryService {

    private final StaffSalaryRepository salaryRepository;
    private final StaffRepository staffRepository;

    public SalaryResponse createSalary(SalaryRequest request) {

        Staff staff = getStaff(request.staffId());

        if (salaryRepository.existsByStaffIdAndSalaryMonth(
                request.staffId(),
                request.salaryMonth())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Salary already exists for this staff and month");
        }

        StaffSalary salary = StaffSalary.builder()
                .staff(staff)
                .salaryMonth(request.salaryMonth())
                .amount(request.amount())
                .paidAmount(BigDecimal.ZERO)
                .status(StaffSalary.PaymentStatus.PENDING)
                .notes(request.notes())
                .build();

        return mapToResponse(
                salaryRepository.save(salary));
    }

    @Transactional(readOnly = true)
    public List<SalaryResponse> getAllSalaries() {

        return salaryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalaryResponse getSalaryById(Long id) {

        return mapToResponse(getSalary(id));
    }

    @Transactional(readOnly = true)
    public List<SalaryResponse> getByStaff(Long staffId) {

        getStaff(staffId);

        return salaryRepository.findByStaffId(staffId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SalaryResponse> getPendingSalaries() {

        return salaryRepository.findByStatus(
                StaffSalary.PaymentStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public SalaryResponse recordPayment(
            Long id,
            SalaryPaymentRequest request) {

        StaffSalary salary = getSalary(id);

        BigDecimal currentPaid = salary.getPaidAmount();

        if (currentPaid == null) {
            currentPaid = BigDecimal.ZERO;
        }

        BigDecimal newPaidAmount = currentPaid.add(request.paidAmount());

        if (newPaidAmount.compareTo(salary.getAmount()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment exceeds salary amount");
        }

        salary.setPaidAmount(newPaidAmount);
        salary.setPaidDate(request.paidDate());
        salary.setPaymentMethod(request.paymentMethod());
        salary.setPaymentReference(
                request.paymentReference());

        if (newPaidAmount.compareTo(salary.getAmount()) == 0) {

            salary.setStatus(StaffSalary.PaymentStatus.PAID);

        } else {

            salary.setStatus(
                    StaffSalary.PaymentStatus.PARTIALLY_PAID);
        }

        return mapToResponse(
                salaryRepository.save(salary));
    }

    public void deleteSalary(Long id) {

        StaffSalary salary = getSalary(id);

        salaryRepository.delete(salary);
    }

    private StaffSalary getSalary(Long id) {

        return salaryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Salary record not found"));
    }

    private Staff getStaff(Long id) {

        return staffRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Staff not found"));
    }

    private SalaryResponse mapToResponse(
            StaffSalary salary) {

        BigDecimal paidAmount = salary.getPaidAmount() != null
                ? salary.getPaidAmount()
                : BigDecimal.ZERO;

        BigDecimal remainingAmount = salary.getAmount().subtract(paidAmount);

        return new SalaryResponse(
                salary.getId(),
                salary.getStaff().getId(),
                salary.getStaff().getFullName(),
                salary.getStaff().getHostel().getId(),
                salary.getSalaryMonth(),
                salary.getAmount(),
                paidAmount,
                remainingAmount,
                salary.getPaidDate(),
                salary.getStatus(),
                salary.getPaymentMethod(),
                salary.getPaymentReference(),
                salary.getNotes());
    }
}