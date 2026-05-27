package com.artcode.booking.app.occurance;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.google.firebase.messaging.FirebaseMessagingException;

public interface OccuranceService {
	
	String getActivityByDate(LocalDate date,UUID userId ,String type);
	
String getActivityByDateForSubAdmin(LocalDate date,String type);
	
	//String getActivityByDateForSubAdmin(LocalDate date);
	
	String cancelBooking (UUID gameId , UUID userId)throws FirebaseMessagingException;
	
	public String getAllBooking(int pageNo, int pageSize, String sortBy, String sortOrder, String status,
			LocalDate date, UUID activityId,LocalTime time, String searchTerm) ;
}
