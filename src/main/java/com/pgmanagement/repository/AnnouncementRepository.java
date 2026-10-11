package com.pgmanagement.repository;

import com.pgmanagement.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository
        extends JpaRepository<Announcement, Long> {

    List<Announcement> findByHostelIdOrderByCreatedAtDesc(
            Long hostelId);
}