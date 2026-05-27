package com.artcode.booking.app.games;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.artcode.booking.app.games.document.GamesDocumentResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.Data;

@Data
public class GamesResponse {
	
	private UUID id;
	
	private UUID activityId;
	
	private String nameOfActivity;
	
	private UUID locationId;
	
	private String location;
	
	@JsonDeserialize(using = LocalDateDeserializer.class)
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonFormat(shape = Shape.STRING ,pattern = "dd-MM-yyyy")
	private LocalDate startDate;
	
	@JsonDeserialize(using = LocalDateDeserializer.class)
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonFormat(shape = Shape.STRING ,pattern = "dd-MM-yyyy")
	private LocalDate endDate;
	
	
	private String thumbnail;
	
	private int noOfSlot;
	
	private long noOfBooking;
	
	private String description;
	
	
	private String status;
	
	private boolean isUpdatable;
	
	private String startTime;
	
	private String endTime;
	
	private String weekDays;
		

//	@JsonDeserialize(using = LocalTimeDeserializer.class)
//	@JsonSerialize(using = LocalTimeSerializer.class)
//	@JsonFormat(shape = Shape.STRING, pattern = "HH:mm")
//	private LocalTime startTime;
//	
//	@JsonDeserialize(using = LocalTimeDeserializer.class)
//	@JsonSerialize(using = LocalTimeSerializer.class)
//	@JsonFormat(shape = Shape.STRING, pattern = "HH:mm")
//	private LocalTime endTime;
	
	List<GamesDocumentResponse> gamesDocumentResponses;

}
