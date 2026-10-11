package com.pgmanagement.repository;

import com.pgmanagement.entity.Room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository
        extends JpaRepository<Room, Long> {

    boolean existsByHostelIdAndRoomNumber(
            Long hostelId,
            String roomNumber);

    List<Room> findByHostelId(
            Long hostelId);

    // Find room only if it belongs to the logged-in owner
    Optional<Room> findByIdAndHostelOwnerId(
            Long roomId,
            Long ownerId);

    // Get rooms only from owner's hostel
    List<Room> findByHostelIdAndHostelOwnerId(
            Long hostelId,
            Long ownerId);

    long countByActiveTrue();

    long countByHostelOwnerIdAndActiveTrue(Long ownerId);
}