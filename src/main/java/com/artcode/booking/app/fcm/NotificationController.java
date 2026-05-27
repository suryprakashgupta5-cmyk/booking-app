package com.artcode.booking.app.fcm;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;



@RestController
//@RequestMapping(RequestMappingConstant.NOTIFICATION)
public class NotificationController {
	
	@Autowired
	private NotificationService service;
	
	
	private static final Logger log = LoggerFactory.getLogger(NotificationController.class);
	
	
	@GetMapping("/get-all-notification-by-userId")
	public ResponseEntity<String> getAllNotificationByUserId (@RequestParam ("userId") UUID userId){
		log.info("get all notification by userId : {}",userId);
		return new ResponseEntity<String>(this.service.getNotificationByUserId(userId),HttpStatus.OK) ; 
		
	}
	
	@PutMapping("/change-notification-status")
	public ResponseEntity<String>  changeNotificationStatus(@RequestParam UUID id) {
		log.info("change notification status : {}",id);
		return new ResponseEntity<String>(this.service.changeNotificationStatus(id),HttpStatus.OK);
	}


}
