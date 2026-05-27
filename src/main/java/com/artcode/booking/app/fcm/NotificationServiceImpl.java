package com.artcode.booking.app.fcm;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.utils.JsonUtils;

import lombok.AllArgsConstructor;



@Service
@AllArgsConstructor
public class NotificationServiceImpl  implements NotificationService{
	
	
	private final NotificationRepository repository;
	private final JsonUtils utils;



	@Override
	public String getNotificationByUserId(UUID userId) {
		// TODO Auto-generated method stub
		List<Notification> notifications = this.repository.findByUserIdOrderByCreatedAtDesc(userId);
		List<NotificationResponse> notificationResponses = notifications.stream()
				.map(notification ->{
					NotificationResponse response = new NotificationResponse();
					response.setId(notification.getId());
					response.setMessage(notification.getDescription());
					response.setTitle(notification.getTitle());
					response.setNotificationDate(notification.getCreatedAt().toLocalDate());
					response.setStatus(notification.getStatus());
					response.setNotificationTime(notification.getCreatedAt().toLocalTime());
					return response;
				}).collect(Collectors.toList());
		
		return utils.objectMapperSuccess(notificationResponses, "get all notification by userId");
	} 

	@Override
	public String changeNotificationStatus(UUID id) {
		// TODO Auto-generated method stub
		Optional<Notification> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Notification notification = optional.get();
			notification.setStatus(true);
			repository.save(notification);
			return	utils.objectMapperSuccess("Notification status changed successfully");
		}
		return utils.objectMapperError("Record not found");
	}
	
	
	
	
	

}
