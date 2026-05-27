package com.artcode.booking.app.fcm;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository  extends JpaRepository<Notification, UUID>{

	List<Notification> findByUserId(UUID userId);
	
	List<Notification> findByAdminNotificationId(UUID adminNotificationId);

	List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId);

}
