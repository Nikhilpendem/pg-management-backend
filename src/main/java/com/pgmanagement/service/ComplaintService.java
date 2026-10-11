package com.pgmanagement.service;

import com.pgmanagement.dto.*;
import com.pgmanagement.entity.Complaint;
import com.pgmanagement.repository.ComplaintRepository;

import com.pgmanagement.entity.Hostel;
import com.pgmanagement.repository.HostelRepository;

import com.pgmanagement.entity.Tenant;
import com.pgmanagement.repository.TenantRepository;

import com.pgmanagement.entity.Staff;
import com.pgmanagement.repository.StaffRepository;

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
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final HostelRepository hostelRepository;
    private final TenantRepository tenantRepository;
    private final StaffRepository staffRepository;

    public ComplaintResponse createComplaint(
            ComplaintRequest request) {

        Hostel hostel = getHostel(request.hostelId());
        Tenant tenant = getTenant(request.tenantId());

        validateTenantHostel(tenant, hostel);

        Complaint complaint = Complaint.builder()
                .hostel(hostel)
                .tenant(tenant)
                .title(request.title())
                .description(request.description())
                .priority(request.priority())
                .status(Complaint.ComplaintStatus.PENDING)
                .build();

        return mapToResponse(
                complaintRepository.save(complaint));
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAllComplaints() {

        return complaintRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long id) {

        return mapToResponse(getComplaint(id));
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getByHostel(Long hostelId) {

        getHostel(hostelId);

        return complaintRepository.findByHostelId(hostelId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getByTenant(Long tenantId) {

        getTenant(tenantId);

        return complaintRepository.findByTenantId(tenantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getByStatus(
            Complaint.ComplaintStatus status) {

        return complaintRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getByStaff(Long staffId) {

        getStaff(staffId);

        return complaintRepository.findByAssignedStaffId(staffId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ComplaintResponse updateStatus(
            Long id,
            ComplaintStatusRequest request) {

        Complaint complaint = getComplaint(id);

        complaint.setStatus(request.status());
        complaint.setResolutionNotes(
                request.resolutionNotes());

        if (request.status() == Complaint.ComplaintStatus.RESOLVED) {

            complaint.setResolvedAt(LocalDateTime.now());

        } else {
            complaint.setResolvedAt(null);
        }

        return mapToResponse(
                complaintRepository.save(complaint));
    }

    public ComplaintResponse assignStaff(
            Long id,
            ComplaintAssignRequest request) {

        Complaint complaint = getComplaint(id);
        Staff staff = getStaff(request.staffId());

        if (!staff.getHostel().getId()
                .equals(complaint.getHostel().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Staff does not belong to this hostel");
        }

        complaint.setAssignedStaff(staff);

        if (complaint.getStatus() == Complaint.ComplaintStatus.PENDING) {

            complaint.setStatus(
                    Complaint.ComplaintStatus.IN_PROGRESS);
        }

        return mapToResponse(
                complaintRepository.save(complaint));
    }

    public void deleteComplaint(Long id) {

        Complaint complaint = getComplaint(id);

        complaintRepository.delete(complaint);
    }

    private Complaint getComplaint(Long id) {

        return complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Complaint not found"));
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

    private Staff getStaff(Long id) {

        return staffRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Staff not found"));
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

    private ComplaintResponse mapToResponse(
            Complaint complaint) {

        Staff staff = complaint.getAssignedStaff();

        return new ComplaintResponse(

                complaint.getId(),

                complaint.getHostel().getId(),
                complaint.getHostel().getName(),

                complaint.getTenant().getId(),
                complaint.getTenant().getFullName(),

                staff != null ? staff.getId() : null,
                staff != null ? staff.getFullName() : null,

                complaint.getTitle(),
                complaint.getDescription(),

                complaint.getPriority(),
                complaint.getStatus(),

                complaint.getResolutionNotes(),

                complaint.getResolvedAt(),
                complaint.getCreatedAt(),
                complaint.getUpdatedAt());
    }
}