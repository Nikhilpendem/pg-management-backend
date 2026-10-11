package com.pgmanagement.service;

import com.pgmanagement.entity.Hostel;
import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.dto.StaffRequest;
import com.pgmanagement.dto.StaffResponse;
import com.pgmanagement.entity.Staff;
import com.pgmanagement.repository.StaffRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StaffService {

    private final StaffRepository staffRepository;
    private final HostelRepository hostelRepository;

    public StaffResponse createStaff(StaffRequest request) {

        Hostel hostel = getHostel(request.hostelId());

        Staff staff = Staff.builder()
                .hostel(hostel)
                .fullName(request.fullName())
                .phone(request.phone())
                .email(request.email())
                .role(request.role())
                .salary(request.salary())
                .joiningDate(
                        request.joiningDate() != null
                                ? request.joiningDate()
                                : LocalDate.now())
                .leavingDate(request.leavingDate())
                .status(
                        request.status() != null
                                ? request.status()
                                : Staff.StaffStatus.ACTIVE)
                .address(request.address())
                .notes(request.notes())
                .build();

        Staff savedStaff = staffRepository.save(staff);

        return mapToResponse(savedStaff);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getAllStaff() {

        return staffRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Long id) {

        Staff staff = getStaff(id);

        return mapToResponse(staff);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getStaffByHostel(Long hostelId) {

        getHostel(hostelId);

        return staffRepository.findByHostelId(hostelId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getActiveStaffByHostel(Long hostelId) {

        getHostel(hostelId);

        return staffRepository.findByHostelIdAndStatus(
                hostelId,
                Staff.StaffStatus.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public StaffResponse updateStaff(
            Long id,
            StaffRequest request) {

        Staff staff = getStaff(id);

        Hostel hostel = getHostel(request.hostelId());

        staff.setHostel(hostel);
        staff.setFullName(request.fullName());
        staff.setPhone(request.phone());
        staff.setEmail(request.email());
        staff.setRole(request.role());
        staff.setSalary(request.salary());
        staff.setJoiningDate(request.joiningDate());
        staff.setLeavingDate(request.leavingDate());
        staff.setStatus(
                request.status() != null
                        ? request.status()
                        : staff.getStatus());
        staff.setAddress(request.address());
        staff.setNotes(request.notes());

        Staff updatedStaff = staffRepository.save(staff);

        return mapToResponse(updatedStaff);
    }

    public StaffResponse deactivateStaff(Long id) {

        Staff staff = getStaff(id);

        staff.setStatus(Staff.StaffStatus.INACTIVE);
        staff.setLeavingDate(LocalDate.now());

        Staff updatedStaff = staffRepository.save(staff);

        return mapToResponse(updatedStaff);
    }

    public void deleteStaff(Long id) {

        Staff staff = getStaff(id);

        staffRepository.delete(staff);
    }

    private Staff getStaff(Long id) {

        return staffRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Staff not found with ID: " + id));
    }

    private Hostel getHostel(Long hostelId) {

        return hostelRepository.findById(hostelId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hostel not found with ID: " + hostelId));
    }

    private StaffResponse mapToResponse(Staff staff) {

        return new StaffResponse(
                staff.getId(),
                staff.getHostel().getId(),
                staff.getHostel().getName(),
                staff.getFullName(),
                staff.getPhone(),
                staff.getEmail(),
                staff.getRole(),
                staff.getSalary(),
                staff.getJoiningDate(),
                staff.getLeavingDate(),
                staff.getStatus(),
                staff.getAddress(),
                staff.getNotes(),
                staff.getCreatedAt(),
                staff.getUpdatedAt());
    }
}