package com.artcode.booking.app.admin.notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.constant.TypeConstant;
import com.artcode.booking.app.fcm.FirebaseMessagingServices;
import com.artcode.booking.app.fcm.Notification;
import com.artcode.booking.app.fcm.NotificationRepository;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.user.UserRepository;
import com.artcode.booking.app.utils.JsonUtils;
import com.artcode.booking.app.utils.UploadFile;
import com.google.firebase.messaging.FirebaseMessagingException;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AdminNotificationServiceImpl  implements AdminNotificationService{
	
	
	private final UploadFile uploadFile;
	private final UserRepository userRepository;
	private final NotificationRepository notificationRepository;
	private final AdminNotificationRepository adminNotificationRepository;
	private final FirebaseMessagingServices firebaseMessagingServices;
	private final JsonUtils utils;
	
	@Override
	public String sendNotification(AdminNotificationRequest request, MultipartFile notificationImage) throws Exception {
	    AdminNotification adminNotification = new AdminNotification();
	    adminNotification.setDescription(request.getDescription());
	    adminNotification.setSendTo(request.getSendTo());
	    adminNotification.setTitle(request.getTitle());

	    String imageUrl = null;
	    if (notificationImage != null) {
	        imageUrl = uploadFile.uploadFile(notificationImage, "notificationImage");
	        adminNotification.setNotificationImage(imageUrl);
	    }

	    this.adminNotificationRepository.save(adminNotification);
	    final String finalImageUrl = imageUrl;

	    // Send to all users
	    if (request.getSendTo().equals(StatusConstant.ALL.value())) {
	        List<User> users = this.userRepository.findByIsDeletedAndType(false, TypeConstant.USER.value());

	        users.stream()
	            .filter(user -> user.getFirebaseToken() != null)
	            .forEach(user -> {
	            	
	            	Notification notification = new Notification();
	            	notification.setAdminNotification(adminNotification);
	            	notification.setUser(user);
	            	this.notificationRepository.save(notification);
	            	
	                try {
	                    firebaseMessagingServices.sendNotification(
	                        request.getTitle(),
	                        request.getDescription(),
	                        user.getFirebaseToken(),
	                        finalImageUrl
	                        
	                    );
	                   
	                } catch (FirebaseMessagingException e) {
	                    e.printStackTrace(); // You can log this instead
	                }
	            });
	    }

	    // Send to selected users
	    else if (request.getSendTo().equals(StatusConstant.SELECTED_USERS.value())) {
	        List<UUID> userIds = request.getUserId(); // Should be List<UUID>

	        userIds.stream()
	            .map(userRepository::findById)
	            .filter(Optional::isPresent)
	            .map(Optional::get)
	            .filter(user -> user.getFirebaseToken() != null)
	            .forEach(user -> {
	            	Notification notification = new Notification();
	            	notification.setAdminNotification(adminNotification);
	            	notification.setUser(user);
	            	this.notificationRepository.save(notification);
	            	
	                try {
	                    firebaseMessagingServices.sendNotification(
	                        request.getTitle(),
	                        request.getDescription(),
	                        user.getFirebaseToken(),
	                        finalImageUrl
	                    );
	                } catch (FirebaseMessagingException e) {
	                    e.printStackTrace(); // Replace with proper logging if needed
	                }
	            });
	    }


	    return utils.objectMapperSuccess("Notification sent successfully");
	}



	@Override
	public String findNotificationById(UUID id) {
		
		Optional<AdminNotification> optional = this.adminNotificationRepository.findById(id);
		if(optional.isPresent()) {
			AdminNotification adminNotification = optional.get();
			AdminNotificationResponse response = new AdminNotificationResponse();
			response.setId(adminNotification.getId());
			response.setNotificationImage(adminNotification.getNotificationImage());
			response.setTitle(adminNotification.getTitle());
			response.setSendTo(adminNotification.getSendTo());
			response.setDescription(adminNotification.getDescription());
			return utils.objectMapperSuccess(response, "Get notification details by id");
			
		}
		// TODO Auto-generated method stub
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String getAllNotification(int pageNo, int pageSize, String sortBy, String sortOrder) {
		// TODO Auto-generated method stub
		Pageable pageable = PageRequest.of(pageNo, pageSize, Direction.fromString(sortOrder), sortBy);
		Page<AdminNotification> page = this.adminNotificationRepository.findBySendToIsNotNullOrderByCreatedAtDesc(pageable); 
		List<AdminNotificationResponse> adminNotificationResponses = page.getContent().stream()
				.map(adminNotification -> {
					AdminNotificationResponse response = new AdminNotificationResponse();
					response.setId(adminNotification.getId());
					response.setNotificationImage(adminNotification.getNotificationImage());
					response.setTitle(adminNotification.getTitle());
					response.setSendTo(adminNotification.getSendTo());
					response.setDescription(adminNotification.getDescription());
					response.setCreatedAt(adminNotification.getCreatedAt());
					return response;
				}).collect(Collectors.toList());
		PageImpl<AdminNotificationResponse> impl = new PageImpl<>(adminNotificationResponses, pageable, page.getTotalElements());
		
		return utils.objectMapperSuccess(impl, "Get all notification");
	}

	@Override
	public String getAllNotificationByUserId(UUID userId) {
		// TODO Auto-generated method stub
		List<Notification> notifications = this.notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
		List<AdminNotificationResponse> adminNotificationResponses = notifications.stream()
				.map(notification -> {
					AdminNotificationResponse response = new AdminNotificationResponse();
					response.setId(notification.getId());
					response.setNotificationImage(notification.getAdminNotification().getNotificationImage() != null ? notification.getAdminNotification().getNotificationImage() : null);
					response.setTitle(notification.getAdminNotification().getTitle() != null ? notification.getAdminNotification().getTitle()  : "");
					response.setCreatedAt(notification.getCreatedAt());
					response.setDescription(notification.getAdminNotification().getDescription() != null ? notification.getAdminNotification().getDescription() : "");
					return response;
				}).collect(Collectors.toList());
		
		
		return utils.objectMapperSuccess(adminNotificationResponses, "Get all notification by userId");
	}

	@Override
	public String deleteNotification(UUID id) {
		// TODO Auto-generated method stub
		adminNotificationRepository.deleteById(id);
		List<Notification> notifications = this.notificationRepository.findByAdminNotificationId(id);
		notificationRepository.deleteAll(notifications);
		return utils.objectMapperSuccess("Delete notification successfully");
	}






	@Override
	public String getUserListOfNotification(UUID adminNotificationId) {
		// TODO Auto-generated method stub
		
		List<UserListResponse> userList=this.notificationRepository.findByAdminNotificationId(adminNotificationId)
		.stream()
		.filter(r-> r.getUser() != null)
		.map(r-> {
			UserListResponse response = new  UserListResponse();
			response.setEmail(r.getUser().getEmail());
			response.setName(r.getUser() != null ? r.getUser().getFirstName()+" "+ r.getUser().getLastName() : r.getUser().getName());
			
			return response;
		})
		.collect(Collectors.toList());
		
		return utils.objectMapperSuccess(userList, "Get user list of notification");
	}

}
