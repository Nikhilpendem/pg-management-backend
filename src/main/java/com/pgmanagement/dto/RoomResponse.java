package com.pgmanagement.dto;

import com.pgmanagement.entity.Bed;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class RoomResponse {

    private Long id;

    private Long hostelId;

    private String roomNumber;

    private Integer sharingCapacity;

    private Integer floor;

    private Boolean active;

    private Integer totalBeds;

    private Integer availableBeds;

    private Integer occupiedBeds;

    private List<BedResponse> beds;

    @Getter
    @Builder
    public static class BedResponse {

        private Long id;

        private Integer bedNumber;

        private Bed.BedStatus status;
    }
}