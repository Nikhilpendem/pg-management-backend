package com.pgmanagement.repository;

import com.pgmanagement.entity.Hostel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HostelRepository
        extends JpaRepository<Hostel, Long> {

    List<Hostel> findAllByOwnerId(
            Long ownerId);

    Optional<Hostel> findByIdAndOwnerId(
            Long hostelId,
            Long ownerId);

    boolean existsByIdAndOwnerId(
            Long hostelId,
            Long ownerId);

    long countByOwnerIdAndActiveTrue(
            Long ownerId);

    long countByActiveTrue();
}