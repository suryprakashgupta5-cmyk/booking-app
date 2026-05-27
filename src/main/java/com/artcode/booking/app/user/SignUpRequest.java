package com.artcode.booking.app.user;

import lombok.Data;

@Data
public class SignUpRequest {
	
	
	
	private String email;
	
	private String password;
	
	private String type;
	
	private String mobileNo;
	
	
	//List<CustomQuestionRequest> dtos;

}
