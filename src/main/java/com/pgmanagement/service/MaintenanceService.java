package com.pgmanagement.service;

import com.pgmanagement.entity.Hostel;
import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.dto.*;
import com.pgmanagement.entity.MaintenanceRequest;
import com.pgmanagement.repository.MaintenanceRepository;
import com.pgmanagement.entity.Staff;
import com.pgmanagement.repository.StaffRepository;
import com.pgmanagement.entity.Tenant;
import com.pgmanagement.repository.TenantRepository;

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
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final HostelRepository hostelRepository;
    private final TenantRepository tenantRepository;
    private final StaffRepository staffRepository;

    public MaintenanceResponseDto createRequest(
            MaintenanceRequestDto request) {

        Hostel hostel = getHostel(request.hostelId());

        Tenant tenant = tenantRepository.findById(request.tenantId())
                .orElseThrow(() -> notFound("Tenant not found"));

        validateTenantHostel(tenant, hostel);

        Staff staff = null;

        if (request.assignedStaffId() != null) {
            staff = getStaff(request.assignedStaffId());
        }

        MaintenanceRequest maintenance = MaintenanceRequest.builder()
                .hostel(hostel)
                .tenant(tenant)
                .assignedStaff(staff)
                .title(request.title())
                .description(request.description())
                .priority(
                        request.priority() != null
                                ? request.priority()
                                : MaintenanceRequest.Priority.MEDIUM)
                .status(MaintenanceRequest.RequestStatus.PENDING)
                .build();

        return mapToResponse(
                maintenanceRepository.save(maintenance));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponseDto> getAllRequests() {

        return maintenanceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MaintenanceResponseDto getRequestById(Long id) {

        return mapToResponse(getRequest(id));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponseDto> getByHostel(Long hostelId) {

        getHostel(hostelId);

        return maintenanceRepository.findByHostelId(hostelId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponseDto> getByTenant(Long tenantId) {

        tenantRepository.findById(tenantId)
                .orElseThrow(() -> notFound("Tenant not found"));

        return maintenanceRepository.findByTenantId(tenantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponseDto> getByStatus(
            MaintenanceRequest.RequestStatus status) {

        return maintenanceRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public MaintenanceResponseDto updateStatus(
            Long id,
            MaintenanceStatusDto request) {

        MaintenanceRequest maintenance = getRequest(id);

        maintenance.setStatus(request.status());

        if (request.assignedStaffId() != null) {
            maintenance.setAssignedStaff(
                    getStaff(request.assignedStaffId()));
        }

        if (request.resolutionNotes() != null) {
            maintenance.setResolutionNotes(
                    request.resolutionNotes());
        }

        if (request.status() == MaintenanceRequest.RequestStatus.RESOLVED) {

            maintenance.setResolvedAt(LocalDateTime.now());
        } else {
            maintenance.setResolvedAt(null);
        }

        return mapToResponse(
                maintenanceRepository.save(maintenance));
    }

    public MaintenanceResponseDto assignStaff(
            Long id,
            Long staffId) {

        MaintenanceRequest maintenance = getRequest(id);

        Staff staff = getStaff(staffId);

        maintenance.setAssignedStaff(staff);

        if (maintenance.getStatus() == MaintenanceRequest.RequestStatus.PENDING) {

            maintenance.setStatus(
                    MaintenanceRequest.RequestStatus.IN_PROGRESS);
        }

        return mapToResponse(
                maintenanceRepository.save(maintenance));
    }

    public void deleteRequest(Long id) {

        MaintenanceRequest maintenance = getRequest(id);

        maintenanceRepository.delete(maintenance);
    }

    private MaintenanceRequest getRequest(Long id) {

        return maintenanceRepository.findById(id)
                .orElseThrow(() -> notFound(
                        "Maintenance request not found"));
    }

    private Hostel getHostel(Long id) {

        return hostelRepository.findById(id)
                .orElseThrow(() -> notFound(
                        "Hostel not found"));
    }

    private Staff getStaff(Long id) {

        return staffRepository.findById(id)
                .orElseThrow(() -> notFound(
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

    private ResponseStatusException notFound(String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }

    private MaintenanceResponseDto mapToResponse(
            MaintenanceRequest maintenance) {

        Staff staff = maintenance.getAssignedStaff();

        return new MaintenanceResponseDto(
                maintenance.getId(),

                maintenance.getHostel().getId(),
                maintenance.getHostel().getName(),

                maintenance.getTenant().getId(),
                maintenance.getTenant().getFullName(),

                staff != null ? staff.getId() : null,
                staff != null ? staff.getFullName() : null,

                maintenance.getTitle(),
                maintenance.getDescription(),

                maintenance.getPriority(),
                maintenance.getStatus(),

                maintenance.getResolutionNotes(),

                maintenance.getCreatedAt(),
                maintenance.getUpdatedAt(),
                maintenance.getResolvedAt());
    }
}