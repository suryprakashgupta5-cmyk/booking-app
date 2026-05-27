package com.artcode.booking.app.games.booking;







import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;

import com.artcode.booking.app.admin.notification.AdminNotification;
import com.artcode.booking.app.admin.notification.AdminNotificationRepository;
import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.fcm.FirebaseMessagingServices;
import com.artcode.booking.app.fcm.Notification;
import com.artcode.booking.app.fcm.NotificationRepository;
import com.artcode.booking.app.occurance.Occurance;
import com.artcode.booking.app.occurance.OccuranceRepository;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.user.UserRepository;
import com.artcode.booking.app.utils.FunctionUtils;
import com.artcode.booking.app.utils.JavaMail;
import com.artcode.booking.app.utils.JsonUtils;
import com.google.firebase.messaging.FirebaseMessagingException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;


@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {
	
	public final static String adminEmail = "fitness@schloss-warnsdorf.de"; 
	
	private final GameBookingRepository repository;
	private final JsonUtils utils;
	private final AdminNotificationRepository adminNotificationRepository;
	private final NotificationRepository notificationRepository;
	private final UserRepository userRepository;
	private final FirebaseMessagingServices firebaseMessagingServices;
	private final OccuranceRepository occuranceRepository;
	private final JavaMail javaMail;
	

	public final static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");



	@Override
	@Transactional(rollbackOn = { Exception.class })
	@Synchronized
	public String bookGame(GameBookingRequest request) throws FirebaseMessagingException  {
		
		UUID occuranceId = request.getGamesId();
		
		GameBooking bookingValid = this.repository.findFirstByUserIdAndOccuranceIdOrderByCreatedAtDesc(request.getUserId(),occuranceId);
		if(bookingValid != null && !bookingValid.getStatus().equals(StatusConstant.CANCELED.value())) {
			return utils.objectMapperError("You have already booked this session");
		}
		
		GameBooking booking = new GameBooking();
		booking.setOccurance(new Occurance(request.getGamesId()));
		booking.setDate(request.getDate());
		booking.setUser(new User(request.getUserId()));
		 booking.setType(StatusConstant.ACTIVITY.value());
		if(request.getStatus().equals(StatusConstant.AVAILABLE.value())) {
			booking.setStatus(StatusConstant.CONFIRMED.value());
			
		} else if(request.getStatus().equals(StatusConstant.WAITING.value())) {
			booking.setStatus(StatusConstant.WAITING.value());
			
		}
		booking =this.repository.save(booking);
	    
		Occurance occurance = occuranceRepository.findById(request.getGamesId()).orElseThrow();
		User user = this.userRepository.findById(request.getUserId()).orElseThrow();
		String activityName = occurance.getGames() != null && occurance.getGames().getActivity() != null ? occurance.getGames().getActivity().getActivity() : "";
	    String firebaseToken = user.getFirebaseToken();
	    
	    
	  
	    String formattedDate = dateFormatter.format(booking.getDate());
	    String formattedTime = occurance.getGames()
	            .getStartTime()
	            .format(DateTimeFormatter.ofPattern("HH:mm"))
	            .toLowerCase();

	    // 4. Notify admin if seats are full
	    String gameStatus =getGameFullStatus(request.getGamesId());
	   // String adminEmail ="fitness@schloss-warnsdorf.de"; 
	    if (StatusConstant.FULL.value().equals(gameStatus)) {

	        sendMailAsync(
                    "Seats Fully Booked for " + activityName,
                    adminEmail,
                    FunctionUtils.fullyBookedMsg(activityName, formattedDate, formattedTime)
                  
            );
	       
	    }
//	    if(user.getFirebaseToken() != null) {
//	    	if(request.getStatus().equals(StatusConstant.AVAILABLE.value())) {
//	    		
//	    	//	String title =  "Booking confirmed";
//	    		String title =  "Buchung bestätigt";
//	    		  
//	    	//String message =  "Your booking for " +activityName + " on " +formattedDate  + " & "+formattedTime+" is confirmed. See you there!";
//	    		String message =  "Ihre Buchung für " +activityName + " am " +formattedDate  + " um "+formattedTime+" Uhr ist bestätigt. Wir sehen uns dort.";
//
//	    		firebaseMessagingServices.sendNotification(title,message,firebaseToken,  null);
//	    		 saveNotification(title, message, user.getId());
//	    		 
//	    	}else {
//	    	//	String title =   "Waiting";
//	    		String title =   "Warteliste";
//	    		
//		    //	String message =   "You are on the waiting list for " +activityName + " on " +formattedDate + " & "+formattedTime+". We’ll notify you if a seat is reserved";
//	    		String message =   "Sie stehen auf der Warteliste für " +activityName + " am " +formattedDate + " am "+formattedTime+"Uhr. Wir benachrichtigen Sie, sobald ein Platz für Sie reserviert ist.";
//
//	    		firebaseMessagingServices.sendNotification(title,message,firebaseToken,null);
//	    		 saveNotification(title, message, user.getId());
//	    	}
//	    	
//	    	
//	    }
	    
	    
	    if (user.getFirebaseToken() != null) {
	        try {
	            if (request.getStatus().equals(StatusConstant.AVAILABLE.value())) {

	                String title = "Buchung bestätigt";
	                String message = "Ihre Buchung für " + activityName + " am " + formattedDate
	                        + " um " + formattedTime + " Uhr ist bestätigt. Wir sehen uns dort.";

	                firebaseMessagingServices.sendNotification(title, message, firebaseToken, null);
	                saveNotification(title, message, user.getId());

	            } else {

	                String title = "Warteliste";
	                String message = "Sie stehen auf der Warteliste für " + activityName
	                        + " am " + formattedDate + " um " + formattedTime
	                        + " Uhr. Wir benachrichtigen Sie, sobald ein Platz frei wird.";

	                firebaseMessagingServices.sendNotification(title, message, firebaseToken, null);
	                saveNotification(title, message, user.getId());
	            }
	        } catch (FirebaseMessagingException ex) {
	            //  Ignore Firebase failure
	            log.warn("Firebase notification failed for userId {} : {}",
	                     user.getId(), ex.getMessage());
	        } catch (Exception ex) {
	            log.error("Unexpected error while sending notification", ex);
	        }
	    }

	    return utils.objectMapperSuccess("Booking is confirmed");
	  
	}
	
	
	void saveNotification(String title,String message,UUID userId) {
		
		AdminNotification adminNotification = new AdminNotification();
		adminNotification.setTitle(title);
		adminNotification.setDescription(message);
		this.adminNotificationRepository.save(adminNotification);
		
		Notification notification = new Notification();
    	notification.setAdminNotification(adminNotification);
    	notification.setUser(new User(userId));
    	this.notificationRepository.save(notification);
	}


	@Override
	public String getStatus() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	
	public String getHistoryByUserId(int pageNo, int pageSize, String sortBy, String sortOrder,
            UUID userId, String status, int isPagination) {

				boolean isUpcoming = StatusConstant.UPCOMING.value().equals(status);
				boolean isCompleted = StatusConstant.COMPLITED.value().equals(status);

			if (!isUpcoming && !isCompleted) {
			return utils.objectMapperError("Invalid status: " + status);
			}

			LocalDateTime now = LocalDateTime.now();

				// Sorting based on status
				Comparator<HistoryResponse> comparator;
				if (isUpcoming) {
				comparator = Comparator.comparing(HistoryResponse::getDate)
				.thenComparing(
				   HistoryResponse::getStartTime,
				   Comparator.nullsLast(Comparator.naturalOrder())
				);
				} else {
				comparator = Comparator.comparing(HistoryResponse::getDate, Comparator.reverseOrder())
				.thenComparing(
				   HistoryResponse::getStartTime,
				   Comparator.nullsLast(Comparator.reverseOrder())
				);
				}

// ---------------- PAGINATION ----------------
				if (isPagination > 0) {
				
				Pageable pageable =
				PageRequest.of(pageNo, pageSize, Direction.fromString(sortOrder), sortBy);
				
				// Fetch all bookings (date-only filtering is NOT enough)
				Page<GameBooking> gameBookings =
				repository.findByUserIdOrderByCreatedAtAsc(pageable, userId);
				
				List<HistoryResponse> filteredList = gameBookings.getContent().stream()
				.filter(booking -> {
				LocalDateTime bookingDateTime =
				       LocalDateTime.of(booking.getDate(), booking.getOccurance().getGames().getEndTime());
				
				return isUpcoming
				       ? bookingDateTime.isAfter(now)
				       : bookingDateTime.isBefore(now);
				})
				.map(this::mapToHistoryResponse)
				.sorted(comparator)
				.toList();

					Page<HistoryResponse> responsePage =
					new PageImpl<>(filteredList, pageable, gameBookings.getTotalElements());
					
					return utils.objectMapperSuccess(responsePage, "get history by userId");
					}

// ---------------- NO PAGINATION ------------------------------------------------
					List<GameBooking> bookings = repository.findByUserIdOrderByCreatedAtAsc(userId);
					
					List<HistoryResponse> responseList = bookings.stream()
					.filter(booking -> {
					LocalDateTime bookingDateTime =
					   LocalDateTime.of(booking.getDate(), booking.getOccurance() != null ? booking.getOccurance().getGames().getEndTime(): booking.getTime());
					
					return isUpcoming
					   ? bookingDateTime.isAfter(now)
					   : bookingDateTime.isBefore(now);
					})
					.map(this::mapToHistoryResponse)
					.sorted(comparator)
					.collect(Collectors.toList());
					
					return utils.objectMapperSuccess(responseList, "get history by userId");
			}

//	public String getHistoryByUserId(int pageNo, int pageSize, String sortBy, String sortOrder,
//            UUID userId, String status, int isPagination) {
//
//		LocalDate today = LocalDate.now();
//		LocalDate boundaryDate = today.minusDays(1);
//
//		boolean isUpcoming = StatusConstant.UPCOMING.value().equals(status);
//		boolean isCompleted = StatusConstant.COMPLITED.value().equals(status);
//
//		if (!isUpcoming && !isCompleted) {
//			return utils.objectMapperError("Invalid status: " + status);
//		}
//
//		// Define sorting logic based on status
//		Comparator<HistoryResponse> comparator;
//		if (isUpcoming) {
//			// Ascending sort
//			comparator = Comparator.comparing(HistoryResponse::getDate)
//					.thenComparing(HistoryResponse::getStartTime, Comparator.nullsLast(Comparator.naturalOrder()));
//		} else {
//			// Descending sort
//			comparator = Comparator.comparing(HistoryResponse::getDate, Comparator.reverseOrder())
//					.thenComparing(HistoryResponse::getStartTime, Comparator.nullsLast(Comparator.reverseOrder()));
//		}
//
//		// If pagination is enabled
//		if (isPagination > 0) {
//			Pageable pageable = PageRequest.of(pageNo, pageSize, Direction.fromString(sortOrder), sortBy);
//			Page<GameBooking> gameBookings;
//
//			if (isUpcoming) {
//				gameBookings = repository.findByUserIdAndDateAfterOrderByCreatedAtAsc(pageable, userId, boundaryDate);
//			} else {
//				gameBookings = repository.findByUserIdAndDateBeforeOrderByCreatedAtAsc(pageable, userId, today);
//			}
//
//			List<HistoryResponse> sortedContent = gameBookings.getContent().stream()
//					.map(this::mapToHistoryResponse)
//					.sorted(comparator)
//					.toList();
//
//			Page<HistoryResponse> responsePage = new PageImpl<>(sortedContent, pageable, gameBookings.getTotalElements());
//			return utils.objectMapperSuccess(responsePage, "get history by userId");
//		}
//
//		// If no pagination
//		List<GameBooking> bookings;
//		if (isUpcoming) {
//			bookings = repository.findByUserIdAndDateAfterOrderByCreatedAtAsc(userId, boundaryDate);
//		} else {
//			bookings = repository.findByUserIdAndDateBeforeOrderByCreatedAtAsc(userId, today);
//		}
//
//		List<HistoryResponse> responseList = bookings.stream()
//				.map(this::mapToHistoryResponse)
//				.sorted(comparator)
//				.collect(Collectors.toList());
//
//		return utils.objectMapperSuccess(responseList, "get history by userId");
//	}


	private HistoryResponse mapToHistoryResponse(GameBooking game) {
	    HistoryResponse response = new HistoryResponse();
	    response.setId(game.getId());
	    response.setDate(game.getDate());
	    response.setStartTime(game.getOccurance() != null ? game.getOccurance().getGames().getStartTime() : game.getTime()) ;
	    response.setEndTime(game.getOccurance() != null ? game.getOccurance().getGames().getEndTime() : null) ;
	    response.setActivityId(game.getOccurance() != null ? game.getOccurance().getGames().getActivity().getId() :null);
	    response.setNameOfActivity(game.getOccurance() != null ? game.getOccurance().getGames().getActivity().getActivity() : game.getType().toLowerCase());
	    response.setStatus(game.getStatus());
	    response.setThumbnail(game.getOccurance() != null ? game.getOccurance().getGames().getThumbnail() : null);
	    response.setType(game.getType());
	    response.setLocationId(game.getOccurance() != null ? game.getOccurance().getGames().getLocation().getId() : null);
	    response.setLocation(game.getOccurance() != null ? game.getOccurance().getGames().getLocation().getLocation() : null);
	    response.setLane(game.getLane()!= null ? game.getLane() : "");
	    return response;
	}




	
	@Override
	@Transactional
	@Synchronized
	public String bookGameForSubAdmin(SubAdminBookingRequest request) {
	    // 1. Prevent duplicate booking
	    if (repository.findByEmailAndOccuranceId(request.getEmail(), request.getGamesId()).isPresent()) {
	        return utils.objectMapperError("You are already booked for this session");
	    }

	    // 2. Create booking
	    GameBooking booking = new GameBooking();
	    booking.setOccurance(new Occurance(request.getGamesId()));
	    booking.setDate(request.getDate());
	    booking.setUser(null);
	    booking.setType(StatusConstant.ACTIVITY.value());
	    booking.setUserName(request.getUserName());
	    booking.setEmail(request.getEmail());
	    booking.setStatus(mapBookingStatus(request.getStatus()));

	    repository.save(booking);
	    
	    Occurance occurance = occuranceRepository.findById(request.getGamesId())
	            .orElseThrow(() -> new IllegalArgumentException("Occurance not found for ID: " + request.getGamesId()));

	    String activityName = occurance.getGames().getActivity().getActivity();
	    String formattedDate = dateFormatter.format(booking.getDate());
	    String formattedTime = occurance.getGames()
	            .getStartTime()
	            .format(DateTimeFormatter.ofPattern("HH:mm"))
	            .toLowerCase();

	    // 4. Notify admin if seats are full
	    String gameStatus =getGameFullStatus(request.getGamesId());
	    if (StatusConstant.FULL.value().equals(gameStatus)) {

	    	
	    	  sendMailAsync(
	                    "Seats Fully Booked for " + activityName,
	                    adminEmail,
	                    FunctionUtils.fullyBookedMsg(activityName, formattedDate, formattedTime)
	                  
	            );
	       
	    }

	    // 5. Success response
	    return utils.objectMapperSuccess("Activity saved successfully");
	}

	/**
	 * Maps request status to booking status.
	 */
	private String mapBookingStatus(String requestStatus) {
	    if (StatusConstant.AVAILABLE.value().equals(requestStatus)) {
	        return StatusConstant.CONFIRMED.value();
	    }
	    if (StatusConstant.WAITING.value().equals(requestStatus)) {
	        return StatusConstant.WAITING.value();
	    }
	    return StatusConstant.PENDING.value(); // fallback (if needed)
	}

	/**
	 * Sends mail asynchronously.
	 * Consider replacing this with Spring @Async for better scalability.
	 */
	private void sendMailAsync(String subject, String to, String body) {
	    new Thread(() -> {
	        try {
	            javaMail.sendMail(subject, to, body, null);
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }).start();
	}

	/**
	 * Checks if all slots for a given occurance are booked.
	 */
	String getGameFullStatus(UUID occuranceId) {
	    return occuranceRepository.findById(occuranceId)
	            .map(occurance -> {
	                long noOfSlot = occurance.getGames().getNoOfSlot();
	                long bookedCount = repository.findByOccuranceIdAndStatus(occuranceId, StatusConstant.CONFIRMED.value()).size();
	                return (noOfSlot == bookedCount) ? StatusConstant.FULL.value() : StatusConstant.NOT_FULL.value();
	            })
	            .orElse(StatusConstant.NOT_FULL.value()); // safe fallback
	}




	@Override
	public String bookSweemingGame(SweemingGameBookingRequest request) throws FirebaseMessagingException {
	    List<GameBooking> existingBookings = this.repository.findByDateAndTypeAndTimeAndLaneAndStatus(
	    request.getDate(), StatusConstant.SWIMMING.value(), request.getTime(), request.getLane(),StatusConstant.CONFIRMED.value()
	    );

//	    if (existingBookings != null && existingBookings.size() >= 2) {
//	     //   return utils.objectMapperError("The booking is full. Please try booking another lane or another time slot.");
//	        return utils.objectMapperError("Die Buchung ist ausgebucht. Bitte versuchen Sie, eine andere Bahn oder ein anderes Zeitfenster zu buchen.");
//
//	    }
	    if (existingBookings != null && existingBookings.size() >= 1) {
		     //   return utils.objectMapperError("The booking is full. Please try booking another lane or another time slot.");
		        return utils.objectMapperError("Die Buchung ist ausgebucht. Bitte versuchen Sie, eine andere Bahn oder ein anderes Zeitfenster zu buchen.");

		    }

	    // Create and save booking
	    GameBooking booking = new GameBooking();
	    booking.setDate(request.getDate());
	    booking.setLane(request.getLane());
	    booking.setType(StatusConstant.SWIMMING.value());
	    booking.setUser(new User(request.getUserId()));
	    booking.setTime(request.getTime());
	    booking.setStatus(StatusConstant.CONFIRMED.value());
	    this.repository.save(booking);
	    
	    User user = this.userRepository.findById(request.getUserId()).orElseThrow();
	 //   String title =  "Booking confirmed";
	    String title =  "Buchung bestätigt";
	    
	    LocalTime time = request.getTime();
	//	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        String formattedTime = time.format(formatter).toLowerCase(); // 03:15 pm
	    
	    
	//	String message =  "Your booking for " +" swimming " + " on " + dateFormatter.format(request.getDate())  + " & "+formattedTime+" is confirmed. See you there!";
	//	String message =  "Ihre Buchung für " +" Schwimmbahnreservierung " + " am " + dateFormatter.format(request.getDate())  + " um "+formattedTime+" Uhr ist bestätigt. Wir sehen uns dort.";
		String message =  "Ihre Buchung für " +" Schwimmbahnreservierung " + " am " + dateFormatter.format(request.getDate())  + " um "+formattedTime+" Uhr ist bestätigt.";

		 
		if(user.getFirebaseToken() != null) {
			firebaseMessagingServices.sendNotification(title,message,user.getFirebaseToken(),  null);
			 saveNotification(title, message, user.getId());
		}
		
	
	    
	    List<GameBooking> existingBookingsOfLane = this.repository.findByDateAndTypeAndTime(
		        request.getDate(), StatusConstant.SWIMMING.value(), request.getTime()
		    );
	    
	   int count  = existingBookingsOfLane.size();

//	    String status = (count >= 4) ? StatusConstant.FREEZE.value() : StatusConstant.OPEN.value();
	    
	    String status = (count >= 2) ? StatusConstant.FREEZE.value() : StatusConstant.OPEN.value();


	    Map<String, Object> response = new HashMap<>();
	    response.put("status", status);
	    return utils.objectMapperSuccess(response, "Swimming booked successfully");
	}



	@Override
	public String bookSweemingGameForSubAdmin(SweemingGameBookingRequest request) {
		// TODO Auto-generated method stub

		
		 List<GameBooking> existingBookings = this.repository.findByDateAndTypeAndTimeAndLaneAndStatus(
			        request.getDate(), StatusConstant.SWIMMING.value(), request.getTime(), request.getLane(),StatusConstant.CONFIRMED.value()
			    );

//			    if (existingBookings != null && existingBookings.size() >= 2) {
//			        return utils.objectMapperError("This booking is full.Try another lane or another time slot");
//			    }
			    
		 if (existingBookings != null && existingBookings.size() >= 1) {
		        return utils.objectMapperError("This booking is full.Try another lane or another time slot");
		    }

			    // Create and save booking
			    GameBooking booking = new GameBooking();
			    booking.setDate(request.getDate());
			    booking.setLane(request.getLane());
			    booking.setType(StatusConstant.SWIMMING.value());
			    booking.setUser(null);
			    booking.setTime(request.getTime());
			    booking.setStatus(StatusConstant.CONFIRMED.value());
			    booking.setUserName(request.getUserName() != null ? request.getUserName() :null);
			    booking.setEmail( request.getEmail () != null ?  request.getEmail() : null);
			    this.repository.save(booking);

			   
			    
			    List<GameBooking> existingBookingsOfLane = this.repository.findByDateAndTypeAndTime(
				        request.getDate(), StatusConstant.SWIMMING.value(), request.getTime()
				    );
			    
			   int count  = existingBookingsOfLane.size();

//			    String status = (count >= 4) ? StatusConstant.FREEZE.value() : StatusConstant.OPEN.value();
			    String status = (count >= 2) ? StatusConstant.FREEZE.value() : StatusConstant.OPEN.value();


			    Map<String, Object> response = new HashMap<>();
			    response.put("status", status);
			    return utils.objectMapperSuccess(response, "Swimming booked successfully");
	}



	
	
	



}
