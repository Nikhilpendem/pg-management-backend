package com.pgmanagement.repository;

import com.pgmanagement.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BedRepository
        extends JpaRepository<Bed, Long> {

    // Existing methods
    Optional<Bed> findByIdAndStatus(
            Long id,
            Bed.BedStatus status);

    long countByStatus(
            Bed.BedStatus status);

    // Owner-based security
    Optional<Bed> findByIdAndRoomHostelOwnerId(
            Long bedId,
            Long ownerId);

    List<Bed> findByRoomIdAndRoomHostelOwnerId(
            Long roomId,
            Long ownerId);

    // Owner-specific dashboard counts
    long countByStatusAndRoomHostelOwnerId(
            Bed.BedStatus status,
            Long ownerId);

    long countByRoomHostelOwnerId(Long ownerId);
}