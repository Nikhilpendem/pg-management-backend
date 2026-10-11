package com.pgmanagement.service;

import com.pgmanagement.entity.Hostel;
import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.dto.*;
import com.pgmanagement.entity.UtilityBill;
import com.pgmanagement.repository.UtilityBillRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UtilityBillService {

    private final UtilityBillRepository billRepository;
    private final HostelRepository hostelRepository;

    public UtilityBillResponse createBill(
            UtilityBillRequest request) {

        Hostel hostel = getHostel(request.hostelId());

        UtilityBill bill = UtilityBill.builder()
                .hostel(hostel)
                .utilityType(request.utilityType())
                .providerName(request.providerName())
                .amount(request.amount())
                .billDate(request.billDate())
                .dueDate(request.dueDate())
                .status(UtilityBill.PaymentStatus.PENDING)
                .notes(request.notes())
                .build();

        return mapToResponse(
                billRepository.save(bill));
    }

    @Transactional(readOnly = true)
    public List<UtilityBillResponse> getAllBills() {

        return billRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UtilityBillResponse getBillById(Long id) {

        return mapToResponse(getBill(id));
    }

    @Transactional(readOnly = true)
    public List<UtilityBillResponse> getByHostel(
            Long hostelId) {

        getHostel(hostelId);

        return billRepository.findByHostelId(hostelId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UtilityBillResponse> getByType(
            UtilityBill.UtilityType utilityType) {

        return billRepository.findByUtilityType(utilityType)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UtilityBillResponse> getPendingBills() {

        return billRepository.findByStatus(
                UtilityBill.PaymentStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public UtilityBillResponse updateBill(
            Long id,
            UtilityBillRequest request) {

        UtilityBill bill = getBill(id);

        Hostel hostel = getHostel(request.hostelId());

        bill.setHostel(hostel);
        bill.setUtilityType(request.utilityType());
        bill.setProviderName(request.providerName());
        bill.setAmount(request.amount());
        bill.setBillDate(request.billDate());
        bill.setDueDate(request.dueDate());
        bill.setNotes(request.notes());

        return mapToResponse(
                billRepository.save(bill));
    }

    public UtilityBillResponse markAsPaid(
            Long id,
            UtilityPaymentRequest request) {

        UtilityBill bill = getBill(id);

        bill.setStatus(UtilityBill.PaymentStatus.PAID);
        bill.setPaidDate(request.paidDate());
        bill.setPaymentMethod(request.paymentMethod());
        bill.setPaymentReference(
                request.paymentReference());

        return mapToResponse(
                billRepository.save(bill));
    }

    public void deleteBill(Long id) {

        UtilityBill bill = getBill(id);

        billRepository.delete(bill);
    }

    private UtilityBill getBill(Long id) {

        return billRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utility bill not found"));
    }

    private Hostel getHostel(Long id) {

        return hostelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hostel not found"));
    }

    private UtilityBillResponse mapToResponse(
            UtilityBill bill) {

        return new UtilityBillResponse(
                bill.getId(),

                bill.getHostel().getId(),
                bill.getHostel().getName(),

                bill.getUtilityType(),
                bill.getProviderName(),
                bill.getAmount(),

                bill.getBillDate(),
                bill.getDueDate(),
                bill.getPaidDate(),

                bill.getStatus(),
                bill.getPaymentMethod(),
                bill.getPaymentReference(),

                bill.getNotes(),

                bill.getCreatedAt(),
                bill.getUpdatedAt());
    }
}