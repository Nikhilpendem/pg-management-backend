package com.pgmanagement.repository;

import com.pgmanagement.entity.HostelSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HostelSettingsRepository
        extends JpaRepository<HostelSettings, Long> {

    Optional<HostelSettings> findByHostelId(Long hostelId);

    boolean existsByHostelId(Long hostelId);
}