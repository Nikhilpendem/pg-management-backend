package com.pgmanagement.repository;

import com.pgmanagement.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByTenantIdOrderByCreatedAtDesc(
            Long tenantId);

    List<Notification> findByTenantIdAndIsReadFalseOrderByCreatedAtDesc(
            Long tenantId);

    long countByTenantIdAndIsReadFalse(Long tenantId);
}