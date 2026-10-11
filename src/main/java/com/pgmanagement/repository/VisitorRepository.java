package com.pgmanagement.repository;

import com.pgmanagement.entity.Visitor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisitorRepository
        extends JpaRepository<Visitor, Long> {

    List<Visitor> findByHostelId(Long hostelId);

    List<Visitor> findByTenantId(Long tenantId);

    List<Visitor> findByStatus(
            Visitor.VisitorStatus status);

    List<Visitor> findByHostelIdAndStatus(
            Long hostelId,
            Visitor.VisitorStatus status);
}