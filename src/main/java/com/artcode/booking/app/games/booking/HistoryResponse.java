package com.artcode.booking.app.games.booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;

import lombok.Data;

@Data
public class HistoryResponse {
	
	private UUID id;
	
	private UUID activityId;
	
	private String nameOfActivity;
	
	@JsonDeserialize(using = LocalDateDeserializer.class)
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonFormat(shape = Shape.STRING ,pattern = "dd-MM-yyyy")
	private LocalDate date;
	
	private String thumbnail;
	
	private String status;
	
	private String type;
	
	private UUID locationId;
	
	private String location;
	
	private String lane;
	
	


	@JsonDeserialize(using = LocalTimeDeserializer.class)
	@JsonSerialize(using = LocalTimeSerializer.class)
	@JsonFormat(shape = Shape.STRING, pattern = "HH:mm")
	private LocalTime startTime;
	
	@JsonDeserialize(using = LocalTimeDeserializer.class)
	@JsonSerialize(using = LocalTimeSerializer.class)
	@JsonFormat(shape = Shape.STRING, pattern = "HH:mm")
	private LocalTime endTime;

}
