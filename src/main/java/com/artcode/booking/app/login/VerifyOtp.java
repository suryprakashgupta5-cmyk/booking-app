package com.artcode.booking.app.login;

import lombok.Data;

@Data
public class VerifyOtp {
	
	private String otp;

	private String userName;

	private String firebaseToken;

	private String os;

	private String version;
	
	private String role;

}

