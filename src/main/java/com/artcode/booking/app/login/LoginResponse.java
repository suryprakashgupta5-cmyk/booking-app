package com.artcode.booking.app.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
	
	private Long id;

	private String name;
	
	private String mobileNo;

	private String email;

	private String token;
	
	private String firebaseToken;
	
	private String profilePic;
	
	private String designation;
	
	

}
