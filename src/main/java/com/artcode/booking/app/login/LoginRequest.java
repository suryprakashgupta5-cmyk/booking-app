package com.artcode.booking.app.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {
	
	//private String userName;
	
	private String email;
	
//	private String type;

	private String password;
	
	private String firebaseToken;
	
	private String appOs;
	
	private String appVersion;

}
