package com.artcode.booking.app.games;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data
public class OccuranceDateResponse {
	
	private UUID id;
	
	private LocalDate date;
	
	private String status;
	

}
