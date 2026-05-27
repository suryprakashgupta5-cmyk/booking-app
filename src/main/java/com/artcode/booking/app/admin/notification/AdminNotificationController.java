package com.artcode.booking.app.admin.notification;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.constant.RequestMappingConstant;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping(RequestMappingConstant.ADMIN_NOTIFICATION)
public class AdminNotificationController {
	
	@Autowired
	AdminNotificationService  service;
	
	 private static final Logger log = LoggerFactory.getLogger(AdminNotificationController.class);
	
	 @PostMapping(value = "/send-notification", consumes = { "multipart/form-data" }, produces = {"application/json" })
	 public ResponseEntity<String>  sendNotification( //@RequestBody AdminNotificationRequest request ,
			@RequestParam String AdminNotificationRequestJson,
			@RequestParam(name = "notificationImage", required = false) MultipartFile notificationImage)throws Exception{
		 log.info("send notification request ; {}",AdminNotificationRequestJson.toString() );
		 ObjectMapper mapper = new ObjectMapper(); 
			mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
			AdminNotificationRequest requests = mapper.readValue(AdminNotificationRequestJson, AdminNotificationRequest.class);
		 return new ResponseEntity<>(this.service.sendNotification(requests, notificationImage),HttpStatus.OK);
		
	}
	
	
	@GetMapping("/find-notification-by-id")
	public ResponseEntity<String>  findNotificationById( @RequestParam UUID id) {
		log.info("find notification by id : {}" ,id);
		 return new ResponseEntity<>(this.service.findNotificationById(id),HttpStatus.OK);

		
	}
	
	@GetMapping("/get-all-notification")
	public ResponseEntity<String>  getAllNotification(@RequestParam( defaultValue = "0") int pageNo,
			@RequestParam( defaultValue = "10") int pageSize,
			@RequestParam( defaultValue = "createdAt") String sortBy,
			@RequestParam( defaultValue = "Desc") String sortOrder ) {
		log.info("get all notification list for admin");
		 return new ResponseEntity<>(this.service.getAllNotification(pageNo, pageSize, sortBy, sortOrder),HttpStatus.OK);
		
	}
	
	@GetMapping("/get-all-notification-by-userId")
	public ResponseEntity<String>  getAllNotificationByUserId(@RequestParam UUID userId) {
		log.info("get all notification by userid : {}" ,userId);
		 return new ResponseEntity<>(this.service.getAllNotificationByUserId(userId),HttpStatus.OK);
	}
	
	@DeleteMapping("/delete-notification")
	public ResponseEntity<String>  deleteNotification(@RequestParam UUID id) {
		log.info("delete-notification  by id: {}",id);
		return new ResponseEntity<>(this.service.deleteNotification(id),HttpStatus.OK);
	}
	
	@GetMapping("/get-user-list-of-notification")
	public ResponseEntity<String>  getUserListOfNotification(@RequestParam UUID adminNotificationId) {
		log.info("get user list of notification by adminNotificationId : {}",adminNotificationId);
		return new ResponseEntity<>(this.service.getUserListOfNotification(adminNotificationId),HttpStatus.OK);

	}

}
