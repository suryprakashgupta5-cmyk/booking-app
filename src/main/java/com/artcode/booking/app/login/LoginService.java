package com.artcode.booking.app.login;

import java.util.UUID;

public interface LoginService {
	
	public String loginForMobile(LoginRequest request) throws Exception;
	
	String login(LoginRequest loginRequest) throws Exception;
	
	String setNewPassword(String email, String password,String type);
	
	String changePassword(ChangePasswordRequest request);
//	
//	String forgetPassword(String email,String businessType) throws Exception;
	
///avadhut
	String forgetPassword(String email,String type) throws Exception;
	
	
	public String verifyOtp(String email, String otp);
	
	String guestLogin() throws Exception;
	

	
//	String userLogin(String userName) throws Exception;
	
	String forgetAdminPassword(String email);
	
	String verifyPassword (String password , UUID id);
	

}

