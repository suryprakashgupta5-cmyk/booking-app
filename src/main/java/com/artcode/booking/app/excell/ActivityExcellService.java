package com.artcode.booking.app.excell;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.games.booking.GameBooking;
import com.artcode.booking.app.games.booking.GameBookingRepository;
import com.artcode.booking.app.occurance.Occurance;
import com.artcode.booking.app.occurance.OccuranceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActivityExcellService {
	
	private final OccuranceRepository repository;
	private final GameBookingRepository gameBookingRepository;

	
	
	
	public ActivityReportExcellResponse getWaitingOrBookedMember(UUID occuranceId) {
	    // Fetch occurance (throw if not found)
	    Occurance occurance = this.repository.findById(occuranceId)
	            .orElseThrow(() -> new RuntimeException("Occurance not found: " + occuranceId));

	    // Fetch all bookings for this occurance
	    List<GameBooking> bookings = this.gameBookingRepository.findByOccuranceId(occuranceId);

	    // Group bookings by status
	    Map<String, List<GameBooking>> groupedBookings = bookings.stream()
	            .collect(Collectors.groupingBy(GameBooking::getStatus));

	    // Booked and waiting lists
	    List<String> bookedList = mapUsers(groupedBookings.get(StatusConstant.CONFIRMED.value()));
	    List<String> waitingList = mapUsers(groupedBookings.get(StatusConstant.WAITING.value()));

	    // Counts
	    String bookedCount = String.valueOf(bookedList.size());
	    String waitingCount = String.valueOf(waitingList.size());

	    // Format times
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
	    String formattedStartTime = occurance.getGames().getStartTime().format(formatter);
	    String formattedEndTime = occurance.getGames().getEndTime().format(formatter);

	    // Build response
	    ActivityReportExcellResponse response = new ActivityReportExcellResponse();
	    response.setId(occurance.getId());
	    response.setActivityId(occurance.getGames().getActivity().getId());
	    response.setActivityName(occurance.getGames().getActivity().getActivity());
	    response.setLocationId(occurance.getGames().getLocation().getId());
	    response.setLocationName(occurance.getGames().getLocation().getLocation());
	    response.setNoOfMember(String.valueOf(occurance.getGames().getNoOfSlot()));
	    response.setStartTime(formattedStartTime);
	    response.setEndTime(formattedEndTime);
	    response.setDate(occurance.getDate());
	    response.setBookedMember(bookedCount);
	    response.setWaitingMember(waitingCount);
	    response.setStatus(occurance.getStatus());
	    response.setBookedMemberList(bookedList);
	    response.setWaitingMemberList(waitingList);

	    return response;
	}

	/**
	 * Utility to map GameBooking list → user display strings
	 */
	private List<String> mapUsers(List<GameBooking> bookings) {
	    if (bookings == null) return Collections.emptyList();
	    return bookings.stream()
	            .map(r -> {
	            	 String name ;
	            	if(r.getUser() == null) {
	            		name = r.getUserName();
	            	}else {
	            		name = r.getUser().getFirstName() != null && r.getUser().getLastName() != null ?  r.getUser().getFirstName()+" "+r.getUser().getLastName(): r.getUser().getName();
	            	}
	                // name = r.getUser() != null ? r.getUser().getFirstName()+" "+r.getUser().getLastName() : r.getUser().getName();
	                String email = r.getUser() != null ? r.getUser().getEmail() : r.getEmail();
	                return name + " (" + email + ")";
	            })
	            .collect(Collectors.toList());
	}

	
	
	
	
	

}
