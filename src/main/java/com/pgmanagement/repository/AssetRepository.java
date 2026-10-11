package com.pgmanagement.repository;

import com.pgmanagement.entity.Asset;
import com.pgmanagement.entity.Asset.AssetCondition;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetRepository
        extends JpaRepository<Asset, Long> {

    List<Asset> findByHostelId(Long hostelId);

    List<Asset> findByCategoryIgnoreCase(String category);

    List<Asset> findByCondition(AssetCondition condition);

    List<Asset> findByHostelIdAndCondition(
            Long hostelId,
            AssetCondition condition);
}