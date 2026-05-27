package com.artcode.booking.app.admin.notification;


import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class AdminNotificationRequest {
	
	private String title;
	
	private String description;
	
	private String sendTo;
	
	private List<UUID> userId;

}
