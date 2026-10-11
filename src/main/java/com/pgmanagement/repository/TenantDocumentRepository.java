package com.pgmanagement.repository;

import com.pgmanagement.entity.TenantDocument;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TenantDocumentRepository
        extends JpaRepository<TenantDocument, Long> {

    List<TenantDocument> findByTenantId(Long tenantId);
}