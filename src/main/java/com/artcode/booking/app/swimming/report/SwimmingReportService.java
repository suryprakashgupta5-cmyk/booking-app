package com.artcode.booking.app.swimming.report;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.excell.SwimmingExcellService;
import com.artcode.booking.app.games.booking.GameBooking;
import com.artcode.booking.app.games.booking.GameBookingRepository;
import com.artcode.booking.app.utils.JsonUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SwimmingReportService {
	
	public final static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

	
	
	private final GameBookingRepository gameBookingRepository;
	private final JsonUtils utils;
	private final SwimmingExcellService swimmingExcellService;
	
	public String getSwimmingReport(LocalDate date) {
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
	    List<String> timeSlots = generateTimeSlots("07:00", "21:30", 30);
	    
	    // Get all bookings for the date and type SWIMMING
	    List<GameBooking> bookings = this.gameBookingRepository.findByDateAndTypeAndStatus(date, StatusConstant.SWIMMING.value(),StatusConstant.CONFIRMED.value());
	    System.out.println("Total bookings: " + bookings.size());
	    List<SwimmingReportResponse> responses = new ArrayList<>();
	    
	    for (String time : timeSlots) {
	        LocalTime timeSlot = LocalTime.parse(time.replaceAll("\\s+", ""), formatter); // handle any space issues
	        LocalTime times = LocalTime.parse(time, formatter);
	        
	        // Filter bookings for the current time slot
	        List<GameBooking> timeSlotBookings = bookings.stream()
	                .filter(b -> b.getTime().equals(timeSlot))
	                .collect(Collectors.toList());
	        

	        
	        List<String> lane1Bookings = timeSlotBookings.stream()
	        	    .filter(b -> b.getLane().equals(StatusConstant.LANE1.value()))
	        	    .map(r -> swimmingExcellService.getUserDisplayName(r) + "    " + "( " + swimmingExcellService.getUserEmail(r) + " )")
	        	    .collect(Collectors.toList());


	        	
	        	 List<String> lane2Bookings = timeSlotBookings.stream()
	 	        	    .filter(b -> b.getLane().equals(StatusConstant.LANE2.value()))
	 	        	    .map(r -> swimmingExcellService.getUserDisplayName(r) + "    " + "( " + swimmingExcellService.getUserEmail(r) + " )")
	 	        	    .collect(Collectors.toList());

	        SwimmingReportResponse response = new SwimmingReportResponse();
	        response.setDate(date);
	      
            DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm");

	         String formattedStartTime = times.format(formatterTime).toLowerCase();
	        response.setTime(formattedStartTime); // Optional: add time field if useful
	        response.setLane1(lane1Bookings );
	        response.setLane2(lane2Bookings);
	        responses.add(response);
	    }

	    return utils.objectMapperSuccess(responses, "get swimming report response");
	}

	public static List<String> generateTimeSlots(String start, String end, int intervalMinutes) {
        List<String> slots = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime startTime = LocalTime.parse(start, formatter);
        LocalTime endTime = LocalTime.parse(end, formatter);

        while (!startTime.isAfter(endTime)) {
            slots.add(startTime.format(formatter));
            startTime = startTime.plusMinutes(intervalMinutes);
        }

        return slots;
    }

}
