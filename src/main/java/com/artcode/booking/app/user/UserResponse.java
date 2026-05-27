package com.artcode.booking.app.user;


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
public class UserResponse {
	
	private UUID id;
	
	private String	name;
	
	private String firstName;
	
	
	private String lastName;
	
	private String email;
	
	private String mobileNo;
	
	private String password ;
	
	private String type;
	
	private String activeStatus;
	
	private String token;
	
	private String refreshToken;
	
	private String profilePic;
	
	private String userName;
	
	private String rating;
	
	private int numberOfBooking;
	
	private double gameAmount;
	
	private String deletedStatus;
	
	@JsonDeserialize(using = LocalDateDeserializer.class)
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonFormat(shape = Shape.STRING ,pattern = "MM-dd-yyyy")
	private LocalDate registrationDate;
	


	
	

}
