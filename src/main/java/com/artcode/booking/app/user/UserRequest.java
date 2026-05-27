package com.artcode.booking.app.user;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class UserRequest {
	

	
	
	private String firstName;
	
	
	private String lastName;
	private String	name;
	

	private String email;
	
	
	private String mobileNo;
	
	
	private String password ;
	
//	private String	userName;
	
	private String token;
	
	private String firebaseToken;
	
	private String appOs;
	
	private String appVersion;
	
//	private UUID gamesId;

}
