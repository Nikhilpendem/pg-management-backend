package com.pgmanagement.service;

import com.pgmanagement.dto.RoomRequest;
import com.pgmanagement.dto.RoomResponse;

import com.pgmanagement.entity.Bed;
import com.pgmanagement.entity.Hostel;
import com.pgmanagement.entity.Owner;
import com.pgmanagement.entity.Room;

import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.repository.OwnerRepository;
import com.pgmanagement.repository.RoomRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RoomService {

        private final RoomRepository roomRepository;

        private final HostelRepository hostelRepository;

        private final OwnerRepository ownerRepository;

        // =====================================================
        // GET CURRENT OWNER
        // =====================================================

        private Owner getCurrentOwner() {

                Authentication authentication = SecurityContextHolder
                                .getContext()
                                .getAuthentication();

                if (authentication == null ||
                                !authentication.isAuthenticated()) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "User is not authenticated");
                }

                String ownerIdString = authentication.getName();

                try {

                        Long ownerId = Long.parseLong(ownerIdString);

                        return ownerRepository.findById(ownerId)

                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.UNAUTHORIZED,
                                                        "Owner not found"));

                } catch (NumberFormatException exception) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid owner identity");
                }
        }

        // =====================================================
        // CREATE ROOM
        // =====================================================

        public RoomResponse createRoom(
                        RoomRequest request) {

                Owner owner = getCurrentOwner();

                // Find hostel only if it belongs to current owner

                Hostel hostel = hostelRepository.findByIdAndOwnerId(
                                request.getHostelId(),
                                owner.getId())

                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Hostel not found"));

                String roomNumber = request.getRoomNumber().trim();

                if (roomRepository.existsByHostelIdAndRoomNumber(
                                request.getHostelId(),
                                roomNumber)) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Room number already exists in this hostel");
                }

                Room room = Room.builder()

                                .roomNumber(roomNumber)

                                .sharingCapacity(
                                                request.getSharingCapacity())

                                .floor(request.getFloor())

                                .active(true)

                                .hostel(hostel)

                                .beds(new ArrayList<>())

                                .build();

                generateBeds(
                                room,
                                request.getSharingCapacity());

                Room savedRoom = roomRepository.save(room);

                return mapToResponse(savedRoom);
        }

        // =====================================================
        // GET ALL ROOMS OF OWNER'S HOSTEL
        // =====================================================

        @Transactional(readOnly = true)
        public List<RoomResponse> getRoomsByHostel(
                        Long hostelId) {

                Owner owner = getCurrentOwner();

                // Verify hostel ownership

                if (!hostelRepository.existsByIdAndOwnerId(
                                hostelId,
                                owner.getId())) {

                        throw new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Hostel not found");
                }

                return roomRepository
                                .findByHostelIdAndHostelOwnerId(
                                                hostelId,
                                                owner.getId())

                                .stream()

                                .map(this::mapToResponse)

                                .toList();
        }

        // =====================================================
        // GET ROOM BY ID
        // =====================================================

        @Transactional(readOnly = true)
        public RoomResponse getRoomById(
                        Long id) {

                Owner owner = getCurrentOwner();

                Room room = findRoomByOwner(id, owner.getId());

                return mapToResponse(room);
        }

        // =====================================================
        // UPDATE ROOM
        // =====================================================

        public RoomResponse updateRoom(
                        Long id,
                        RoomRequest request) {

                Owner owner = getCurrentOwner();

                Room room = findRoomByOwner(id, owner.getId());

                if (!room.getHostel().getId().equals(
                                request.getHostelId())) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Room cannot be moved to another hostel");
                }

                String roomNumber = request.getRoomNumber().trim();

                boolean numberChanged = !room.getRoomNumber().equals(roomNumber);

                if (numberChanged &&
                                roomRepository.existsByHostelIdAndRoomNumber(
                                                request.getHostelId(),
                                                roomNumber)) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Room number already exists in this hostel");
                }

                updateBeds(
                                room,
                                request.getSharingCapacity());

                room.setRoomNumber(roomNumber);

                room.setFloor(
                                request.getFloor());

                room.setSharingCapacity(
                                request.getSharingCapacity());

                Room updatedRoom = roomRepository.save(room);

                return mapToResponse(updatedRoom);
        }

        // =====================================================
        // DELETE ROOM
        // =====================================================

        public void deleteRoom(
                        Long id) {

                Owner owner = getCurrentOwner();

                Room room = findRoomByOwner(id, owner.getId());

                boolean hasOccupiedBeds = room.getBeds()

                                .stream()

                                .anyMatch(bed -> bed.getStatus() == Bed.BedStatus.OCCUPIED);

                if (hasOccupiedBeds) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Cannot delete a room containing occupied beds");
                }

                roomRepository.delete(room);
        }

        // =====================================================
        // FIND ROOM BY OWNER
        // =====================================================

        private Room findRoomByOwner(
                        Long roomId,
                        Long ownerId) {

                return roomRepository
                                .findByIdAndHostelOwnerId(
                                                roomId,
                                                ownerId)

                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Room not found"));
        }

        // =====================================================
        // GENERATE BEDS
        // =====================================================

        private void generateBeds(
                        Room room,
                        Integer sharingCapacity) {

                for (int i = 1; i <= sharingCapacity; i++) {

                        Bed bed = Bed.builder()

                                        .bedNumber(i)

                                        .status(
                                                        Bed.BedStatus.AVAILABLE)

                                        .room(room)

                                        .build();

                        room.getBeds().add(bed);
                }
        }

        // =====================================================
        // UPDATE BED COUNT
        // =====================================================

        private void updateBeds(
                        Room room,
                        Integer newCapacity) {

                List<Bed> beds = room.getBeds();

                long occupiedBeds = beds.stream()

                                .filter(bed -> bed.getStatus() == Bed.BedStatus.OCCUPIED)

                                .count();

                if (newCapacity < occupiedBeds) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "New capacity cannot be less than occupied beds");
                }

                if (newCapacity < beds.size()) {

                        beds.removeIf(bed ->

                        bed.getBedNumber() > newCapacity &&

                                        bed.getStatus() != Bed.BedStatus.OCCUPIED);
                }

                int currentCount = beds.size();

                for (int i = currentCount + 1; i <= newCapacity; i++) {

                        Bed bed = Bed.builder()

                                        .bedNumber(i)

                                        .status(
                                                        Bed.BedStatus.AVAILABLE)

                                        .room(room)

                                        .build();

                        beds.add(bed);
                }
        }

        // =====================================================
        // MAP ENTITY TO RESPONSE
        // =====================================================

        private RoomResponse mapToResponse(
                        Room room) {

                List<RoomResponse.BedResponse> bedResponses =

                                room.getBeds()

                                                .stream()

                                                .sorted(
                                                                Comparator.comparing(
                                                                                Bed::getBedNumber))

                                                .map(bed -> RoomResponse.BedResponse.builder()

                                                                .id(bed.getId())

                                                                .bedNumber(
                                                                                bed.getBedNumber())

                                                                .status(
                                                                                bed.getStatus())

                                                                .build())

                                                .toList();

                int totalBeds = room.getBeds().size();

                int availableBeds = (int) room.getBeds()

                                .stream()

                                .filter(bed -> bed.getStatus() == Bed.BedStatus.AVAILABLE)

                                .count();

                int occupiedBeds = (int) room.getBeds()

                                .stream()

                                .filter(bed -> bed.getStatus() == Bed.BedStatus.OCCUPIED)

                                .count();

                return RoomResponse.builder()

                                .id(room.getId())

                                .hostelId(
                                                room.getHostel().getId())

                                .roomNumber(
                                                room.getRoomNumber())

                                .sharingCapacity(
                                                room.getSharingCapacity())

                                .floor(
                                                room.getFloor())

                                .active(
                                                room.getActive())

                                .totalBeds(totalBeds)

                                .availableBeds(availableBeds)

                                .occupiedBeds(occupiedBeds)

                                .beds(bedResponses)

                                .build();
        }
}