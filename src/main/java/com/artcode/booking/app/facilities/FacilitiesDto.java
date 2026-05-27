package com.artcode.booking.app.facilities;


import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import com.artcode.booking.app.facilities.image.FacilitiesImageResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;


import lombok.Data;

@Data
public class FacilitiesDto {
	
	private UUID id;
	
	private String title;
	
	private String description;
	

//	@JsonDeserialize(using = LocalTimeDeserializer.class)
//	@JsonSerialize(using = LocalTimeSerializer.class)
//	@JsonFormat(shape = Shape.STRING, pattern = "HH:mm")
//	private LocalTime startTime;
//	
//
//	@JsonDeserialize(using = LocalTimeDeserializer.class)
//	@JsonSerialize(using = LocalTimeSerializer.class)
//	@JsonFormat(shape = Shape.STRING, pattern = "HH:mm")
//	private LocalTime endTime;
	
	List<FacilitiesImageResponse> facilitiesImageResponses;
	

}
