package com.artcode.booking.app.occurance;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;
import com.google.firebase.messaging.FirebaseMessagingException;


@RestController
@RequestMapping(RequestMappingConstant.OCCURANCE)
public class OccuranceController {
	
	@Autowired
	private OccuranceService service;
	
	private static final Logger log = LoggerFactory.getLogger(OccuranceController.class);
	
	@GetMapping("/get-activity-by-date")
	ResponseEntity<String> getActivityByDate(@RequestParam( required = true)
	@DateTimeFormat (pattern = "dd-MM-yyyy") LocalDate date,
	@RequestParam UUID userId,
	@RequestParam String type
	) {
		log.info("get activity by date",date);
		
		return new ResponseEntity<>(this.service.getActivityByDate(date,userId,type),HttpStatus.OK);
		
	}
	
	@GetMapping("/get-activity-by-date-for-subadmin")
	ResponseEntity<String> getActivityByDateForSubAdmin(@RequestParam(required = true)@DateTimeFormat (pattern = "dd-MM-yyyy") LocalDate date,
	@RequestParam (required = true) String type){
		log.info("get activity by date",date);
		return new ResponseEntity<>(this.service.getActivityByDateForSubAdmin(date,type),HttpStatus.OK);
	}
	
//	@GetMapping("/get-activity-by-date-for-subadmin")
//	ResponseEntity<String> getActivityByDateForSubAdmin(@RequestParam(required = true)
//	@DateTimeFormat (pattern = "dd-MM-yyyy") LocalDate date){
//		log.info("get activity by date",date);
//		return new ResponseEntity<>(this.service.getActivityByDateForSubAdmin(date),HttpStatus.OK);
//	}
	
	@PutMapping("/cancel-booking")
	ResponseEntity<String>  cancelBooking(@RequestParam UUID gameId, @RequestParam  UUID userId) throws FirebaseMessagingException{
		log.info("cancel booking by gameId : {} and userId : {}",gameId,userId);
		return new ResponseEntity<>(this.service.cancelBooking(gameId, userId),HttpStatus.OK);
		
	}
	
	@GetMapping("/get-all-bookings")
	public ResponseEntity<String> getAllBooking(
	        @RequestParam(defaultValue = "0") int pageNo,
	        @RequestParam(defaultValue = "10") int pageSize,
	        @RequestParam(defaultValue = "createdAt") String sortBy,
	        @RequestParam(defaultValue = "Desc") String sortOrder,
	        @RequestParam(required = false) String status,
	        @RequestParam(required = false) 
	        @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate date,
	        @RequestParam(required = false)UUID activityId,
	        @RequestParam(required = false) 
	        @DateTimeFormat(pattern = "HH:mm") LocalTime time,
	        @RequestParam(required = false) String searchTerm) {
		log.info("get all booking list");
		return new ResponseEntity<>(this.service.getAllBooking(pageNo, pageSize, sortBy, sortOrder, status, date,activityId, time, searchTerm),HttpStatus.OK);
	}


}
