package com.artcode.booking.app.occurance;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.artcode.booking.app.activity.Activity;
import com.artcode.booking.app.admin.notification.AdminNotification;
import com.artcode.booking.app.admin.notification.AdminNotificationRepository;
import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.fcm.FirebaseMessagingServices;
import com.artcode.booking.app.fcm.Notification;
import com.artcode.booking.app.fcm.NotificationRepository;
import com.artcode.booking.app.games.booking.GameBooking;
import com.artcode.booking.app.games.booking.GameBookingRepository;
import com.artcode.booking.app.games.booking.GameBookingResponse;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.utils.JsonUtils;
import com.google.firebase.messaging.FirebaseMessagingException;

import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
public class OccuranceServiceImpl implements OccuranceService {

	private final OccuranceRepository repository;
	private final JsonUtils utils;
	private final GameBookingRepository bookingRepository;
	private final FirebaseMessagingServices firebaseMessagingServices;
	private final AdminNotificationRepository adminNotificationRepository;
	private final NotificationRepository notificationRepository;

	


	public final static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

   

	@Override
	public String getActivityByDate(LocalDate date, UUID userId, String type) {
	    LocalTime now = LocalTime.now();
	    LocalDate today = LocalDate.now();
	    // Define time ranges
	    LocalTime morningStart = LocalTime.of(6, 0);   // 06:00
	    LocalTime morningEnd   = LocalTime.of(13, 0);  // 13:00

	    List<OccuranceResponse> occurances = this.repository
	            .findByDateAndStatusAndIsDeletedOrderByCreatedAtAsc(date, StatusConstant.SCHEDULED.value(),false)
	            .stream()
	            .map(r -> getResponse(r, userId))
	            .filter(resp -> {
                // If date is today, skip past times
                if (date.equals(today)) {
                    return !resp.getEndTime().isBefore(now);
                }
                // If future date, include all
                return true;
            })
	            .filter(resp -> {
	                LocalTime startTime = resp.getStartTime();

	                if ("MORNING".equalsIgnoreCase(type)) {
	                    // between 06:00 and 13:00 (inclusive of start, exclusive of end)
	                    return !startTime.isBefore(morningStart) && startTime.isBefore(morningEnd);
	                } 
	                else if ("WEEKLY".equalsIgnoreCase(type)) {
	                    // after 13:00
	                    return startTime.isAfter(morningEnd) || startTime.equals(morningEnd);
	                }
	                // if no type filter, return all
	                return true;
	            })
	            .sorted(Comparator.comparing(OccuranceResponse::getDate)
	                              .thenComparing(OccuranceResponse::getStartTime))
	            .collect(Collectors.toList());

	    return utils.objectMapperSuccess(occurances, "get activity by date");
	}

	
	@Override 
	public String getActivityByDateForSubAdmin(LocalDate date,String type) {

	    LocalDate today = LocalDate.now();
	    LocalTime now = LocalTime.now();
	  

	    // Define time ranges
	    LocalTime morningStart = LocalTime.of(6, 0);   // 06:00
	    LocalTime morningEnd   = LocalTime.of(13, 0);  // 13:00
	    


	    List<OccuranceResponse> occurances = this.repository
	            .findByDateAndIsDeletedAndStatus(date,false, StatusConstant.SCHEDULED.value())
	            .stream()
	            .map(r -> getResponse(r))
	            .filter(resp -> {
	                // If date is today, skip past times
	                if (date.equals(today)) {
	                    return !resp.getEndTime().isBefore(now);
	                }
	                // If future date, include all
	                return true;
	            })
	            .filter(resp -> {
	                LocalTime startTime = resp.getStartTime();

	                if ("MORNING".equalsIgnoreCase(type)) {
	                    // between 06:00 and 13:00 (inclusive of start, exclusive of end)
	                    return !startTime.isBefore(morningStart) && startTime.isBefore(morningEnd);
	                } 
	                else if ("WEEKLY".equalsIgnoreCase(type)) {
	                    // after 13:00
	                    return startTime.isAfter(morningEnd) || startTime.equals(morningEnd);
	                }
	                // if no type filter, return all
	                return true;
	            })

	            .sorted(Comparator.comparing(OccuranceResponse::getDate)
	                              .thenComparing(OccuranceResponse::getStartTime))
	            .collect(Collectors.toList());

	    return utils.objectMapperSuccess(occurances, "get activity by date");
	}
	
	
	

	OccuranceResponse getResponse(Occurance occurance, UUID userId) {

		OccuranceResponse response = new OccuranceResponse();
		response.setId(occurance.getId());
		response.setDescription(occurance.getGames()!= null ? occurance.getGames().getDescription() : "");
		response.setDate(occurance.getDate());
		response.setNoOfSlot(getNoOfSlot(occurance));
		response.setThumbnail(occurance.getGames().getThumbnail());
		response.setActivityId(occurance.getGames().getActivity().getId());
		response.setNameOfActivity(occurance.getGames().getActivity().getActivity());
		response.setStartTime(occurance.getGames().getStartTime());
		response.setEndTime(occurance.getGames().getEndTime());
		response.setStatus(checkGameAvaibalityStatus(occurance.getId()));
		response.setBookingStatus(getBookingStatus(userId, occurance.getId()));
		response.setLocationId(occurance.getGames().getLocation() != null ? occurance.getGames().getLocation().getId() :null);
		response.setLocation(occurance.getGames().getLocation() != null ? occurance.getGames().getLocation().getLocation(): "");
		return response;

	}
	
	

	


	  
	  
//	  @Scheduled(cron = "0 */1 * * * *") // every minute
//	  public void runCronForSendReminder() throws FirebaseMessagingException {
//	      // Use your users' timezone (set explicitly if you know it)
//	     
//	      LocalDate today = LocalDate.now();
//	     
//	      LocalTime timeNow = LocalTime.now();
//
//          DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
//
//	      DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
//
//	      System.out.println("Cron executed for reminder"+LocalDateTime.now());
//
//	      // =========================
//	      // 1) Occurrence-based games
//	      // =========================
//	      List<Occurance> occurances = this.repository.findByDate(today);
//	      if (occurances != null && !occurances.isEmpty()) {
//	          for (Occurance occ : occurances) {
//	              if (occ == null || occ.getGames() == null ) continue;
//	              
//
//	              LocalTime gameTime = occ.getGames().getStartTime();
//	              if (gameTime == null) continue;
//
//	              LocalDate gameDate = occ.getDate() != null ? occ.getDate() : today;
//	              String activityName =
//	                  occ.getGames().getActivity() != null
//	                      ? occ.getGames().getActivity().getActivity()
//	                      : "game";
//
//	              // Only confirmed bookings for occurrence-based games
//	              List<GameBooking> bookings = this.bookingRepository
//	                  .findByOccuranceIdAndStatus(occ.getId(), StatusConstant.CONFIRMED.value());
//	              if (bookings == null || bookings.isEmpty()) continue;
//
//	              for (GameBooking b : bookings) {
//	            	  if(b.isReminder() == false) {
//	                  if (b == null || b.getUser() == null) continue;
//	                  maybeSendReminder(gameDate, gameTime, activityName, b.getUser(),  timeFmt, dateFmt);
//
//	                  b.setReminder(true);
//	                  this.bookingRepository.save(b);
//	            	  }
//	              }
//	          }
//	      }
//
//	      // ======================================
//	      // 2) Swimming bookings (no Occurrence)
//	      // ======================================
//	      List<GameBooking> swimBookings =
//	          this.bookingRepository.findByDateAndTypeAndStatus(today, StatusConstant.SWIMMING.value(),StatusConstant.CONFIRMED.value());
//	      if (swimBookings != null && !swimBookings.isEmpty()) {
//	          for (GameBooking booking : swimBookings) {
//	        	  if(!booking.isReminder()) {
//	              if (booking == null || booking.getUser() == null) continue;
//
//	              LocalTime gameTime = booking.getTime();
//	              if (gameTime == null) continue;
//
//	              LocalDate gameDate = booking.getDate() != null ? booking.getDate() : today;
//	              String activityName =
//	                  booking.getType() != null ? booking.getType().toLowerCase() : "game";
//	              maybeSendReminder(gameDate, gameTime, activityName, booking.getUser(),  timeFmt, dateFmt);
//
//	              booking.setReminder(true);
//	              this.bookingRepository.save(booking);
//
//	        	  }
//	          }
//	      }
//	  }
//
//
//	  
//	  private void maybeSendReminder(
//		        LocalDate gameDate,
//		        LocalTime gameTime,
//		        String activityName,
//		        User user,
//		        DateTimeFormatter timeFmt,
//		        DateTimeFormatter dateFmt) throws FirebaseMessagingException {
//
//		    LocalDateTime now = LocalDateTime.now();
//		    LocalDateTime start = LocalDateTime.of(gameDate, gameTime);
//
//		 //   long minutesUntilStart = Duration.between(now, start).toMinutes();
//		    long minutes = Duration.between(LocalDateTime.now(), LocalDateTime.of(gameDate, gameTime)).toMinutes();
//System.out.println("minite is "+ minutes);
//
//		    // buffer range (halt time)
//		    if (minutes >= 9 && minutes <= 11) {
//
//		        if (user.getFirebaseToken() == null || user.getFirebaseToken().isBlank()) return;
//
//		        String title = "Erinnerung";
//		        String msg = "Ihr " + activityName + " ist für den "
//		                + gameDate.format(dateFmt)
//		                + " um " + gameTime.format(timeFmt)
//		                + ". Bereiten Sie sich vor!";
//
//		        firebaseMessagingServices.sendNotification(title, msg, user.getFirebaseToken(), null);
//		        saveNotification(title, msg, user.getId());
//		    }
//		}

	
	@Scheduled(cron = "0 */1 * * * *") // runs every minute
	public void runCronForSendReminder() throws FirebaseMessagingException {

	    LocalDate today = LocalDate.now();
	    LocalTime timeNow = LocalTime.now();

	    DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
	    DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy");

	    System.out.println("Cron executed at: " + LocalDateTime.now());

	    // =================================
	    // 1) Occurrence-based game bookings
	    // =================================
	    List<Occurance> occurances = this.repository.findByDate(today);
	    if (occurances != null && !occurances.isEmpty()) {

	        for (Occurance occ : occurances) {
	            if (occ == null || occ.getGames() == null) continue;

	            LocalTime gameTime = occ.getGames().getStartTime();
	            if (gameTime == null) continue;

	            LocalDate gameDate = occ.getDate() != null ? occ.getDate() : today;
	            String activityName = occ.getGames().getActivity() != null
	                    ? occ.getGames().getActivity().getActivity()
	                    : "game";

	            List<GameBooking> bookings = this.bookingRepository
	                    .findByOccuranceIdAndStatus(occ.getId(), StatusConstant.CONFIRMED.value());
	            if (bookings == null || bookings.isEmpty()) continue;

	            for (GameBooking b : bookings) {
	                if (b == null || b.isReminder()) continue; // Already sent

	                if (maybeSendReminder(gameDate, gameTime, activityName,
	                        b.getUser(), timeFmt, dateFmt)) {

	                    b.setReminder(true);   // set ONLY after success
	                    this.bookingRepository.save(b);
	                }
	            }
	        }
	    }

	    // =================================
	    // 2) Swimming-type bookings
	    // =================================
	    List<GameBooking> swimBookings =
	            this.bookingRepository.findByDateAndTypeAndStatus(
	                    today,
	                    StatusConstant.SWIMMING.value(),
	                    StatusConstant.CONFIRMED.value());

	    if (swimBookings != null && !swimBookings.isEmpty()) {

	        for (GameBooking booking : swimBookings) {
	            if (booking == null || booking.isReminder()) continue;

	            LocalTime gameTime = booking.getTime();
	            if (gameTime == null) continue;

	            LocalDate gameDate = booking.getDate() != null ? booking.getDate() : today;
	            String activityName = booking.getType() != null
	                    ? booking.getType()
	                    : "game";
	            activityName = activityName.equals(StatusConstant.SWIMMING.value())? "Schwimmen" : "game";
	            if (maybeSendReminder(gameDate, gameTime, activityName,
	                    booking.getUser(), timeFmt, dateFmt)) {

	                booking.setReminder(true); // Only after sending
	                this.bookingRepository.save(booking);
	            }
	        }
	    }
	}

	
	private boolean maybeSendReminder(
	        LocalDate gameDate,
	        LocalTime gameTime,
	        String activityName,
	        User user,
	        DateTimeFormatter timeFmt,
	        DateTimeFormatter dateFmt) throws FirebaseMessagingException {

	    if (user == null) return false;

	    LocalDateTime now = LocalDateTime.now();
	    LocalDateTime start = LocalDateTime.of(gameDate, gameTime);

	    long minutes = Duration.between(now, start).toMinutes();

	    System.out.println("Reminder check → minutes: " + minutes
	            + " | user=" + user.getId()
	            + " | start=" + start);

	    // Ignore if the game has already started
	    if (minutes < 0) return false;

	    // Safe window - 100% reliable
	    if (minutes >= 9 && minutes <= 11) {

	        if (user.getFirebaseToken() == null || user.getFirebaseToken().isBlank()) {
	            return false; // Cannot send
	        }

	        String title = "Erinnerung";
//	        String msg = "Ihr " + activityName + " ist für den "
//	                + gameDate.format(dateFmt)
//	                + " um " + gameTime.format(timeFmt)
//	                + ". Bereiten Sie sich vor!";
	        
	        String msg = "Ihr/e "+activityName+" ist am "+gameDate.format(dateFmt)+" um "+gameTime.format(timeFmt)+". Bitte bereiten Sie sich vor!";
	               
	        		

	        // Send Firebase notification
	        firebaseMessagingServices.sendNotification(title, msg, user.getFirebaseToken(), null);

	        // Save to database
	        saveNotification(title, msg, user.getId());

	        return true;  // SUCCESS → main method will set reminder = true
	    }

	    return false; // Not in the window
	}



	  String getNoOfSlot(Occurance occurance) {
	    int totalSlots = occurance.getGames().getNoOfSlot();
	    List<GameBooking> bookings = this.bookingRepository
	        .findByOccuranceIdAndStatus(occurance.getId(), StatusConstant.CONFIRMED.value());

	    long bookedSlots = bookings.size(); // or .stream().count()

	    int remainingSlots = totalSlots - (int) bookedSlots;

	    return remainingSlots <= 0 ? "Full" : String.valueOf(remainingSlots);
	}


	String getBookingStatus(UUID userId, UUID occuranceId) {

		
		GameBooking booking = this.bookingRepository.findFirstByUserIdAndOccuranceIdOrderByCreatedAtDesc(userId, occuranceId); 
		
		if (booking != null) {
			if (booking.getStatus().equals(StatusConstant.CONFIRMED.value())) {
				return StatusConstant.BOOKED.value();
			} else if (booking.getStatus().equals(StatusConstant.WAITING.value())) {
				return StatusConstant.WAITING.value();
			} else if (booking.getStatus().equals(StatusConstant.CANCELED.value())) {
				return StatusConstant.AVAILABLE.value();
			}

		} else {
			return StatusConstant.AVAILABLE.value();
		}
		return null;

	}
	
	

	public String checkGameAvaibalityStatus(UUID id) {
		Optional<Occurance> optional = this.repository.findById(id);
		if (optional.isPresent()) {
			Occurance occurance = optional.get();
			int teamSize = occurance.getGames().getNoOfSlot();
			List<String> status = new ArrayList<>();
			status.add(StatusConstant.CONFIRMED.value());
			status.add(StatusConstant.WAITING.value());
			List<GameBooking> bookings = this.bookingRepository.findByOccuranceIdAndStatusIn(occurance.getId(), status);
			int count = bookings.size();

			int remaining = teamSize - count;

			if (remaining <= 0) {
				return StatusConstant.WAITING.value(); // all slots booked
			} else {
				return StatusConstant.AVAILABLE.value(); // slots are available
			}
		}

		return null; // or you could return a default status or throw exception if occurance not
						// found
	}

	@Override
	public String cancelBooking(UUID id, UUID userId) throws FirebaseMessagingException {
	    Optional<GameBooking> optionalBooking = bookingRepository.findById(id);
	    if (!optionalBooking.isPresent()) {
	        return utils.objectMapperError("Record not found");
	    }

	    GameBooking bookingToCancel = optionalBooking.get();
	    bookingToCancel.setStatus(StatusConstant.CANCELED.value());
	    bookingRepository.save(bookingToCancel);

	   
	    
	    sendBookingNotification(
		        bookingToCancel,
		        "Buchung storniert",
		        "Ihre Buchung für %s am %s um %s Uhr wurde storniert."
		    );
	    

	    // Promote next waiting user (if any) for same occurance
	    if (StatusConstant.ACTIVITY.value().equals(bookingToCancel.getType())) {
	        GameBooking waitingBooking = bookingRepository.findFirstByOccuranceIdAndStatusOrderByCreatedAtAsc(
	            bookingToCancel.getOccurance().getId(),
	            StatusConstant.WAITING.value()
	        );

	        if (waitingBooking != null) {
	            waitingBooking.setStatus(StatusConstant.CONFIRMED.value());
	            bookingRepository.save(waitingBooking);
	            
	          //  String title = "Booking confirmed";
	            String title = "Buchung bestätigt";
	        //    String suffix = waitingBooking.getOccurance().getGames().getStartTime() .getHour() < 12 ? "am" : "pm";
	            
	            LocalTime time = waitingBooking.getOccurance().getGames().getStartTime();
	          //  DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
	            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

	            String formattedTime = time.format(formatter).toLowerCase(); // 03:15 pm
	            
	            
	          //  String msg = "Your waiting list booking for "+waitingBooking.getOccurance().getGames().getActivity().getActivity()+" on " + dateFormatter.format(waitingBooking.getDate()) + " & "+  formattedTime+ " is now confirmed.";
	          //  String msg = "Ihre Wartelistenbuchung für "+waitingBooking.getOccurance().getGames().getActivity().getActivity()+" am " + dateFormatter.format(waitingBooking.getDate()) + " um "+  formattedTime+ " Uhr ist nun bestätigt.";
	            String msg = "Sie sind für "+ waitingBooking.getOccurance().getGames().getActivity().getActivity() +" am "+ dateFormatter.format(waitingBooking.getDate()) +" um "+ formattedTime+" von der Warteliste in den Kurs umgebucht worden. Wir sehen und dort.";
	            if(waitingBooking.getUser().getFirebaseToken() != null) {
	            	  firebaseMessagingServices.sendNotification(title, msg, waitingBooking.getUser().getFirebaseToken(), null);
	            	  saveNotification(title, msg, waitingBooking.getUser().getId());
	            }
	           
	            

	           
	        }
	    }

	    return utils.objectMapperSuccess("Activity is canceled");
	}

	private void sendBookingNotification(GameBooking booking, String title, String messageTemplate) throws FirebaseMessagingException {
	    String activityName;
	   //  title = "Cancel booking";
	     title = "Buchung storniert";
	    if (StatusConstant.SWIMMING.value().equals(booking.getType())) {
	       // activityName = "Swimming";
	        activityName = "Schwimmbahnreservierung";
	    } else {
	        activityName = booking.getOccurance() != null &&
	                       booking.getOccurance().getGames() != null &&
	                       booking.getOccurance().getGames().getActivity() != null
	                     ? booking.getOccurance().getGames().getActivity().getActivity()
	                     : "";
	    }

	    String firebaseToken = booking.getUser() != null ? booking.getUser().getFirebaseToken() : null;
	    UUID userId = booking.getUser() != null ? booking.getUser().getId() : null;

	    if (firebaseToken != null && userId != null) {
	    	LocalTime time = booking.getOccurance() != null ? booking.getOccurance().getGames().getStartTime():booking.getTime();
        
	            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

	            String formattedTime = time.format(formatter).toLowerCase(); // 03:15 pm

	     //   String msg = "Your booking for "+activityName+" on " + dateFormatter.format(booking.getDate()) + " & "+  formattedTime + " has been cancelled.";
	        String msg = "Ihre Buchung für "+activityName +" am "+dateFormatter.format(booking.getDate()) +" um "+formattedTime +"Uhr wurde storniert.";


	        // 1. Send Firebase notification
	        firebaseMessagingServices.sendNotification(title, msg, firebaseToken, null);

	        // 2. Save notification in DB
	        saveNotification(title, msg, userId);
	    }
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

	
	OccuranceResponse getResponse(Occurance occurance) {
   		OccuranceResponse response = new OccuranceResponse();
		response.setId(occurance.getId());
		response.setDescription(occurance.getGames().getDescription());
		response.setDate(occurance.getDate());
		response.setNoOfSlot(getNoOfSlot(occurance));
		response.setThumbnail(occurance.getGames().getThumbnail());
		response.setActivityId(occurance.getGames().getActivity().getId());
		response.setNameOfActivity(occurance.getGames().getActivity().getActivity());
		response.setStartTime(occurance.getGames().getStartTime());
		response.setEndTime(occurance.getGames().getEndTime());
		response.setStatus(checkGameAvaibalityStatus(occurance.getId()));
		response.setLocationId(occurance.getGames().getLocation() != null ? occurance.getGames().getLocation().getId() :null);
		response.setLocation(occurance.getGames().getLocation() != null ? occurance.getGames().getLocation().getLocation(): "");
		return response;

	}

	@Override
	public String getAllBooking(int pageNo, int pageSize, String sortBy, String sortOrder, String status,
			LocalDate date,UUID activityId, LocalTime time, String searchTerm) {
		
		
		List<GameBooking> gameBookings = this.bookingRepository.findAll();
		
		// Filter & sort records
	    List<GameBooking> filteredSortedRecords = filterOccurance(gameBookings, status, date, activityId,time, searchTerm, sortBy, sortOrder);
	 // Convert to response list
	    List<GameBookingResponse> responseList = filteredSortedRecords.stream()
	            .map(item -> getBookingResponse(item))
	            .collect(Collectors.toList());
	   return getPaginatedEmiResponse(responseList, pageNo, pageSize);
	    
	    
	}
	
	
	private String getPaginatedEmiResponse(List<GameBookingResponse> responseList, int pageNo, int pageSize) {
	    int total = responseList.size();
	    int fromIndex = Math.min(pageNo * pageSize, total);
	    int toIndex = Math.min(fromIndex + pageSize, total);
	    List<GameBookingResponse> pagedContent = responseList.subList(fromIndex, toIndex);
 
	    Map<String, Object> response = new HashMap<>();
	    response.put("content", pagedContent);
	    response.put("totalPages", (int) Math.ceil((double) total / pageSize));
	    response.put("totalElements", total);
	    response.put("size", pageSize);
	    response.put("number", pageNo);
	    response.put("numberOfElements", pagedContent.size());
	    response.put("first", pageNo == 0);
	    response.put("last", toIndex >= total);
	    response.put("empty", pagedContent.isEmpty());
	    response.put("pageable", Map.of(
	            "sort", Map.of("sorted", true, "unsorted", false, "empty", false),
	            "offset", fromIndex,"pageNumber", pageNo,"pageSize", pageSize,
	            "paged", true, "unpaged", false ));
 
	    return utils.objectMapperSuccess(response, "emi collection details with pagination");
	}
	
	
	
	GameBookingResponse getBookingResponse(GameBooking booking) {
		GameBookingResponse response = new GameBookingResponse();
		response.setId(booking.getId());
//		 if(booking.getUser() == null){
//			response.setUserName(booking.getUserName());
//		}else  {
//			response.setUserName(booking.getUser().getFirstName() != null ? (booking.getUser().getFirstName()+" "+ booking.getUser().getLastName()):booking.getUser().getName());
//		}
		 
		 if (booking.getUser() == null) {
			    response.setUserName(booking.getUserName());
			} else {
			    String first = booking.getUser().getFirstName();
			    String last = booking.getUser().getLastName();
			    
			    // Check if firstName exists, then check if lastName exists to avoid "null"
			    response.setUserName(first != null 
			        ? (first + (last != null ? " " + last : "")).trim() 
			        : booking.getUser().getName());
			}
		 
		response.setActivityName(booking.getOccurance() != null ? booking.getOccurance().getGames().getActivity().getActivity() : booking.getType().toLowerCase());
		response.setDate(booking.getDate());
		 LocalTime startTime = booking.getOccurance() != null ? booking.getOccurance().getGames().getStartTime() : booking.getTime();
		 
       //  DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
         String formattedStartTime;
         if(startTime != null) {
        	 formattedStartTime = startTime.format(formatter).toLowerCase();
     		response.setTime(formattedStartTime);


         }
         
		
		response.setStatus(booking.getStatus());
		return response; 
	} 
		



	private List<GameBooking> filterOccurance(List<GameBooking> gameBookings, String status, LocalDate date,UUID activityId,
			LocalTime time, String searchTerm ,String sortBy, String sortOrder) { 
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

		Stream<GameBooking> stream = gameBookings.stream().filter(booking -> {
			if (!StringUtils.isBlank(searchTerm)) {
				String term = searchTerm.toLowerCase();
				User user = booking.getUser();
				String type = booking.getType();
				Activity activity = booking.getOccurance() != null ? booking.getOccurance().getGames().getActivity() : null;

				return Stream
						.of(booking.getUserName() != null ? booking.getUserName() : "",
								activity != null && activity.getActivity() != null ? activity.getActivity() : "",
										type,	
							//			location != null ? 	location.getLocation() :"",
								user != null && user.getName() != null ? user.getName() : "",
										user != null && user.getFirstName() != null ?  user.getFirstName()+user.getLastName():""		
									)
						.anyMatch(field -> field.toLowerCase().contains(term));
			}
			return true;
		}).filter(booking -> {
			if (date != null) {
				LocalDate bookingDate = booking.getDate();
				return bookingDate != null && bookingDate.format(formatter).equals(date.format(formatter));
			}
			return true;
		}).filter(booking -> {
			if (activityId != null) {
				return activityId.equals(booking.getOccurance() != null && booking.getOccurance().getGames() != null ? 
						booking.getOccurance().getGames().getActivity().getId() : null);
			}
			return true;
		}).filter(booking -> {
			if (!StringUtils.isBlank(status)) {
				return status.equalsIgnoreCase(booking.getStatus());
			}
			return true;
		}).filter(booking -> {
				    if (time != null) {
				        LocalTime bookingTime = booking.getTime();
				        LocalTime startTime = booking.getOccurance().getGames().getStartTime();
				        LocalTime endTime = booking.getOccurance().getGames().getEndTime();
				        return (bookingTime != null && bookingTime.equals(time))
				            || (startTime != null && startTime.equals(time))
				            || (endTime != null && endTime.equals(time));
				    }
				    return true; 
				}).filter(booking -> {
			return true;
		});

		  return stream.sorted(getEmiComparator(sortBy, sortOrder)).collect(Collectors.toList());
	} 
	
	
	private Comparator<GameBooking> getEmiComparator(String sortBy, String sortOrder) {
		   
		boolean isAsc = "asc".equalsIgnoreCase(sortOrder);
 
	    Comparator<GameBooking> comparator;
	            comparator = Comparator.comparing(
	            		GameBooking::getCreatedAt,
	                Comparator.nullsLast(Comparator.naturalOrder()));
 
	    return isAsc ? comparator : comparator.reversed();
	} 

	


}
