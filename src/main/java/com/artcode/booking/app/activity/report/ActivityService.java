package com.artcode.booking.app.activity.report;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.artcode.booking.app.activity.Activity;
import com.artcode.booking.app.admin.notification.AdminNotification;
import com.artcode.booking.app.admin.notification.AdminNotificationRepository;
import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.excell.SwimmingExcellService;
import com.artcode.booking.app.fcm.FirebaseMessagingServices;
import com.artcode.booking.app.fcm.Notification;
import com.artcode.booking.app.fcm.NotificationRepository;
import com.artcode.booking.app.games.Games;
import com.artcode.booking.app.games.booking.GameBooking;
import com.artcode.booking.app.games.booking.GameBookingRepository;
import com.artcode.booking.app.location.Location;
import com.artcode.booking.app.occurance.Occurance;
import com.artcode.booking.app.occurance.OccuranceRepository;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.utils.JsonUtils;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActivityService {
	
	public final static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

	
	
	private final OccuranceRepository repository;
	private final GameBookingRepository gameBookingRepository;
	private final JsonUtils utils;
	private final FirebaseMessagingServices firebaseMessagingServices;
	private final AdminNotificationRepository adminNotificationRepository;
	private final NotificationRepository notificationRepository;
	private final  SwimmingExcellService swimmingExcellService;
	

	String activityReport(int pageNo, int pageSize, String sortBy, String sortOrder,String searchTerm , String status ,LocalDate startDate , LocalDate endDate,UUID activityId) {
		
		Specification<Occurance>specification = occuranceSpecification(status,startDate,endDate,searchTerm,activityId);
	   Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "date"));

		
		Page<Occurance> page = this.repository.findAll(specification, pageable);
		
		List<ActivityReportResponse> responses = page.getContent().stream()
				.map(occurance -> getReportResponse(occurance) )
				.collect(Collectors.toList());
		
		PageImpl<ActivityReportResponse> impl = new PageImpl<>(responses, pageable, page.getTotalElements());
		
		return utils.objectMapperSuccess(impl, "get all activity report");
		
	}
	
	Specification<Occurance>occuranceSpecification( String status,LocalDate startDate,LocalDate endDate,String searchTerm,UUID activityId){
		Specification<Occurance>specification = new Specification<Occurance>() {
			
			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public Predicate toPredicate(Root<Occurance> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
				List<Predicate>predicates = new ArrayList<>();
				
				Join<Occurance, Games> gamesJoin = root.join("games");
				Join<Games, Activity> activityJoin = gamesJoin.join("activity");
				Join<Games, Location> locationJoin = gamesJoin.join("location");

			        // Filter by status
			        if (!StringUtils.isEmpty(status)) {
			            Predicate gameStatus = criteriaBuilder.equal(gamesJoin.get("status"), status);
			            predicates.add(gameStatus);
			        }
			       

			    	if (startDate != null && endDate != null) {
						
						Predicate date = criteriaBuilder.between(root.get("date"),
								startDate, endDate);
						predicates.add(date);
					}
			        
			        
			        
			        if (!StringUtils.isBlank(searchTerm)) {
			            String searchPattern = "%" + searchTerm.toLowerCase() + "%";


			        }
			        
			        if(activityId != null) {
			        	Predicate activity = criteriaBuilder.equal(activityJoin.get("id"), activityId);
			            predicates.add(activity);
			        }


				query.where(criteriaBuilder.and(predicates.toArray(new Predicate[] {}))/* .IN(INCLAUSE) */)
				.orderBy(criteriaBuilder.desc(root.get("date")));
				return query.getRestriction();
			}
		};
		return specification;
	}
	
	public String updateActivityStatus(UUID occuranceId, String status) {
	    Optional<Occurance> optional = this.repository.findById(occuranceId);

	    if (optional.isPresent()) {
	        Occurance occurance = optional.get();
	        occurance.setStatus(status);
	        this.repository.save(occurance);

	        List<GameBooking> bookings = this.gameBookingRepository.findByOccuranceIdAndStatus(
	            occurance.getId(), StatusConstant.CONFIRMED.value()
	        );

	        LocalTime time = occurance.getGames().getStartTime();
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

	        String formattedTime = time.format(formatter).toLowerCase();

	        String title = "Cancel Activity";
	        String formattedDate = dateFormatter.format(occurance.getDate());
	        String msg = "We’re sorry! The " + occurance.getGames().getActivity().getActivity() +
	                     " scheduled for " + formattedDate + " & " + formattedTime + " has been cancelled.";

	        //  Run notification sending in a new thread
	        new Thread(() -> {
	            for (GameBooking booking : bookings) {
	                if (booking.getUser().getFirebaseToken() != null) {
	                    try {
	                        firebaseMessagingServices.sendNotification(title, msg, booking.getUser().getFirebaseToken(), null);
	                        saveNotification(title, msg, booking.getUser().getId());
	                    } catch (Exception e) {
	                        // Log error if needed
	                        System.err.println("Notification error: " + e.getMessage());
	                    }
	                }
	            }
	        }).start();

	        return utils.objectMapperSuccess("Activity status updated. Notifications will be sent in background.") ;
	    } else {
	        return  utils.objectMapperError("Occurance not found.") ;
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
	
	
	ActivityReportResponse getReportResponse(Occurance occurance) {
		
		ActivityReportResponse response = new ActivityReportResponse();
		response.setId(occurance.getId());
		response.setActivityId(occurance.getGames().getActivity().getId());
		response.setActivityName(occurance.getGames().getActivity().getActivity());
		response.setLocationId(occurance.getGames().getLocation().getId());
		response.setLocationName(occurance.getGames().getLocation().getLocation());
		response.setNoOfMember(String.valueOf(occurance.getGames().getNoOfSlot()));
		 LocalTime startTime = occurance.getGames().getStartTime();
		 LocalTime endTime = occurance.getGames().getEndTime();
         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

         String formattedStartTime = startTime.format(formatter).toLowerCase();
         String formattedEnTime = endTime.format(formatter).toLowerCase();
		
		response.setStartTime(formattedStartTime);
		response.setEndTime(formattedEnTime);
		response.setDate(occurance.getDate());
		Map<String, Object> map = getWaitingOrBookedMember(occurance);
		long bookedMember = (long) map.get("bookedMember");
		long waitingMember = (long) map.get("waitingMember");
		
		String booked = bookedMember > 0 ? String.valueOf(bookedMember) : "0";
		String waiting = waitingMember > 0 ? String.valueOf(waitingMember) : "0";
		
		response.setWaitingMember(waiting);
		response.setBookedMember(booked);
		response.setStatus(occurance.getStatus());
		
		return response;
		
	}
	
	Map<String, Object> getWaitingOrBookedMember(Occurance occurance){
		List<GameBooking> bookings = this.gameBookingRepository.findByOccuranceId(occurance.getId());
		
		long bookedMember = bookings.stream()
				.filter(r-> r.getStatus().equals(StatusConstant.CONFIRMED.value()))
				.count();
		
		long waitingMember = bookings.stream()
				.filter(r-> r.getStatus().equals(StatusConstant.WAITING.value()))
				.count();
		
		Map<String, Object> map = new HashMap<>();
		map.put("bookedMember", bookedMember);
		map.put("waitingMember", waitingMember);
		return map;
		
	}
	
	String getMemberList(UUID occuranceId , String type){
		List<GameBooking> bookings = this.gameBookingRepository.findByOccuranceId(occuranceId);
		

		
		List<String> bookedList = bookings.stream()
			    .filter(r -> r.getStatus().equals(StatusConstant.CONFIRMED.value()))
			    .map(r -> swimmingExcellService.getUserDisplayName(r) + "   (" + swimmingExcellService.getUserEmail(r) + " )")
			    .collect(Collectors.toList());
		

		
		List<String> waitingList = bookings.stream()
			    .filter(r -> r.getStatus().equals(StatusConstant.WAITING.value()))
			    .map(r -> swimmingExcellService.getUserDisplayName(r) + "   (" + swimmingExcellService.getUserEmail(r) + " )")
			    .collect(Collectors.toList());
		
		Map<String, Object> map = new HashMap<>();
		map.put("bookedList", bookedList);
		map.put("waitingList", waitingList);
		
		return utils.objectMapperSuccess(map, "get member list");
	}
	
	
	

}
