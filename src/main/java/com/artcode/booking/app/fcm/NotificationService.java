package com.artcode.booking.app.fcm;

import java.util.UUID;

public interface NotificationService {
	
	String getNotificationByUserId(UUID userId);
	
	String changeNotificationStatus(UUID id);

}
