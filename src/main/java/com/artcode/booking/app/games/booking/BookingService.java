package com.artcode.booking.app.games.booking;

import java.util.UUID;

import com.google.firebase.messaging.FirebaseMessagingException;



public interface BookingService {
	
	String bookGame(GameBookingRequest request)throws FirebaseMessagingException;
	
	String bookGameForSubAdmin(SubAdminBookingRequest request);
	
	String getStatus();
	
	String getHistoryByUserId(int pageNo, int pageSize, String sortBy, String sortOrder,UUID userId, String status ,int isPagination );
	
	String bookSweemingGame(SweemingGameBookingRequest request)throws FirebaseMessagingException;
	
	String bookSweemingGameForSubAdmin(SweemingGameBookingRequest request);
	
	

}
