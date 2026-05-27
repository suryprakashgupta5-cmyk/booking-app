package com.artcode.booking.app.admin.notification;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;



public interface AdminNotificationService {
	
	String sendNotification(AdminNotificationRequest request , MultipartFile notificationImage)throws Exception;
	
	String findNotificationById(UUID id);
	
	String getAllNotification(int pageNo, int pageSize, String sortBy, String sortOrder );
	
	String getAllNotificationByUserId(UUID userId);
	
	String deleteNotification(UUID id);
	
	String getUserListOfNotification(UUID adminNotificationId);

}
