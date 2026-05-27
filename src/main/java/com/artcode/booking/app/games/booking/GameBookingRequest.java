package com.artcode.booking.app.games.booking;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.Data;

@Data
public class GameBookingRequest {
	
	private UUID gamesId;
	
	private UUID  userId;
	
//	private Long amount;
//	
//	private Long numberOfBooking;
	
	@JsonDeserialize(using = LocalDateDeserializer.class)
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonFormat(shape = Shape.STRING ,pattern = "dd-MM-yyyy")
	private LocalDate date;
	
	private String status;
	
	
	
//	private String currency;
//	
//	private String email;
//	
//	private String customerName;
	
//	private String transactionId;

}
