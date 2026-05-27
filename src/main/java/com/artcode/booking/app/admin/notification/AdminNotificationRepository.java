package com.artcode.booking.app.admin.notification;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminNotificationRepository extends JpaRepository<AdminNotification, UUID>{

	Page<AdminNotification> findBySendToIsNotNullOrderByCreatedAtDesc(Pageable pageable);



}
