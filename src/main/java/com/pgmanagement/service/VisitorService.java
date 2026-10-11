package com.pgmanagement.service;

import com.pgmanagement.entity.Hostel;
import com.pgmanagement.repository.HostelRepository;

import com.pgmanagement.entity.Tenant;
import com.pgmanagement.repository.TenantRepository;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.Visitor;
import com.pgmanagement.repository.VisitorRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VisitorService {

    private final VisitorRepository visitorRepository;
    private final HostelRepository hostelRepository;
    private final TenantRepository tenantRepository;

    public VisitorResponse createVisitor(
            VisitorRequest request) {

        Hostel hostel = getHostel(request.hostelId());

        Tenant tenant = getTenant(request.tenantId());

        validateTenantHostel(tenant, hostel);

        Visitor visitor = Visitor.builder()
                .hostel(hostel)
                .tenant(tenant)
                .visitorName(request.visitorName())
                .visitorPhone(request.visitorPhone())
                .relationship(request.relationship())
                .purpose(request.purpose())
                .notes(request.notes())
                .checkInTime(LocalDateTime.now())
                .status(Visitor.VisitorStatus.CHECKED_IN)
                .build();

        return mapToResponse(
                visitorRepository.save(visitor));
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getAllVisitors() {

        return visitorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VisitorResponse getVisitorById(Long id) {

        return mapToResponse(getVisitor(id));
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getByHostel(
            Long hostelId) {

        getHostel(hostelId);

        return visitorRepository.findByHostelId(hostelId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getByTenant(
            Long tenantId) {

        getTenant(tenantId);

        return visitorRepository.findByTenantId(tenantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getActiveVisitors() {

        return visitorRepository.findByStatus(
                Visitor.VisitorStatus.CHECKED_IN)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public VisitorResponse checkoutVisitor(
            Long id,
            VisitorCheckoutRequest request) {

        Visitor visitor = getVisitor(id);

        if (visitor.getStatus() == Visitor.VisitorStatus.CHECKED_OUT) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Visitor has already checked out");
        }

        if (request.checkOutTime()
                .isBefore(visitor.getCheckInTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Check-out time cannot be before check-in time");
        }

        visitor.setCheckOutTime(
                request.checkOutTime());

        visitor.setStatus(
                Visitor.VisitorStatus.CHECKED_OUT);

        return mapToResponse(
                visitorRepository.save(visitor));
    }

    public void deleteVisitor(Long id) {

        Visitor visitor = getVisitor(id);

        visitorRepository.delete(visitor);
    }

    private Visitor getVisitor(Long id) {

        return visitorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Visitor not found"));
    }

    private Hostel getHostel(Long id) {

        return hostelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hostel not found"));
    }

    private Tenant getTenant(Long id) {

        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tenant not found"));
    }

    private void validateTenantHostel(
            Tenant tenant,
            Hostel hostel) {

        if (tenant.getBed() == null ||
                tenant.getBed().getRoom() == null ||
                tenant.getBed().getRoom().getHostel() == null ||
                !tenant.getBed()
                        .getRoom()
                        .getHostel()
                        .getId()
                        .equals(hostel.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tenant does not belong to this hostel");
        }
    }

    private VisitorResponse mapToResponse(
            Visitor visitor) {

        return new VisitorResponse(
                visitor.getId(),

                visitor.getHostel().getId(),
                visitor.getHostel().getName(),

                visitor.getTenant().getId(),
                visitor.getTenant().getFullName(),

                visitor.getVisitorName(),
                visitor.getVisitorPhone(),
                visitor.getRelationship(),
                visitor.getPurpose(),

                visitor.getCheckInTime(),
                visitor.getCheckOutTime(),

                visitor.getStatus(),

                visitor.getNotes());
    }
}