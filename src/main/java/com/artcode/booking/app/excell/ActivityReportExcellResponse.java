package com.artcode.booking.app.excell;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActivityReportExcellResponse {
	
	private UUID id;
	
	@JsonDeserialize(using = LocalDateDeserializer.class)
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonFormat(shape = Shape.STRING ,pattern = "dd-MM-yyyy")
	private LocalDate date;
	
	
	private String startTime;
	
	private String endTime;
	
	private String email;
	
	private String mobileNo;
	
	private UUID LocationId;
	
	private String locationName;
	
	private UUID activityId;
	
	private String activityName;
	
	private String noOfMember;
	
	private String bookedMember;
	
	private String waitingMember;
	
	private String status;
	
	private List<String> bookedMemberList;
	
	private List<String> waitingMemberList;


}
