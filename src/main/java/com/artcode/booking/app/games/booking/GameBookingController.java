package com.artcode.booking.app.games.booking;



import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;
import com.google.firebase.messaging.FirebaseMessagingException;


@RestController
@RequestMapping(RequestMappingConstant.GAME_BOOKING)
public class GameBookingController {
	
	private static final Logger log = LoggerFactory.getLogger(GameBookingController.class);
	
	@Autowired
	BookingService service;
	
	@PostMapping("/book-game")
	ResponseEntity<String> bookGame(@RequestBody  GameBookingRequest request ) throws FirebaseMessagingException{
		log.info("book activity request : {}",request.toString());
		
		return new ResponseEntity<>(this.service.bookGame(request),HttpStatus.OK);
		
	}
	
	@GetMapping("/get-history-by-userId")
	ResponseEntity<String> getHistoryByUserId(@RequestParam(defaultValue = "0") int pageNo,
			@RequestParam(defaultValue = "10") int pageSize,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam( defaultValue = "Desc") String sortOrder, 
			@RequestParam UUID userId, 
			@RequestParam String status,
			@RequestParam(defaultValue = "0") int isPagination
			 ) {
		log.info("get history by userId : {} and status : {}",userId,status);
		return new ResponseEntity<>(this.service.getHistoryByUserId(pageNo, pageSize, sortBy, sortOrder, userId, status,isPagination),HttpStatus.OK);
		
		
	}
	
	@PostMapping("/book-game-for-subadmin")
	ResponseEntity<String>bookGameForSubAdmin( @RequestBody SubAdminBookingRequest request) {
		log.info("book activity request  by subAdmin: {}",request.toString());
		return new ResponseEntity<>(this.service.bookGameForSubAdmin(request),HttpStatus.OK);	
	}
	
	@PostMapping("/book-sweeming-game")
	ResponseEntity<String>bookSweemingGame(@RequestBody SweemingGameBookingRequest request) throws FirebaseMessagingException {
		log.info("book sweeming game : {}",request.toString());
		return new ResponseEntity<>(this.service.bookSweemingGame(request),HttpStatus.OK);	
		
	}
	
	@PostMapping("/book-sweeming-game-for-subadmin")
	ResponseEntity<String> bookSweemingGameForSubAdmin(@RequestBody SweemingGameBookingRequest request) {
		log.info("book sweeming game for subAdmin: {}",request.toString());
		return new ResponseEntity<>(this.service.bookSweemingGameForSubAdmin(request),HttpStatus.OK);	
	}

}
