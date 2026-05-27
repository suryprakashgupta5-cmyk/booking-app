package com.artcode.booking.app.login;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;



@RestController
@RequestMapping(RequestMappingConstant.LOGIN)
public class LoginController {
	
	
	private final LoginService loginService;
	
	
	public LoginController(LoginService loginService) {
		super();
		this.loginService = loginService;
	}

	private static final Logger log = LoggerFactory.getLogger(LoginController.class);
	
	
	@PostMapping("/login-for-mobile")
	public ResponseEntity<String> loginForMobile(@RequestBody LoginRequest request) throws Exception{
		log.info("login for business and client : {}",request);
		return new ResponseEntity<String>(this.loginService.loginForMobile(request),HttpStatus.OK);
	}
	
	@PostMapping("/login-for-admin")
	public ResponseEntity<String> loginForAdmin(@RequestBody LoginRequest request) throws Exception{
		log.info("login for business and client : {}",request);
		return new ResponseEntity<String>(this.loginService.login(request),HttpStatus.OK);
	}
	
	@PostMapping("/login-for-guest")
	public ResponseEntity<String>  guestLogin () throws Exception{
		log.info("login for guest : {}");
		return new ResponseEntity<String>(this.loginService.guestLogin(),HttpStatus.OK);
	}
	
	
	@PostMapping("/set-new-password")
	public ResponseEntity<String> setNewPassword(@RequestParam ("email") String email,@RequestParam ("password")String password
			,@RequestParam (required = false)	String type) throws Exception{

		log.info("new password email : {} : password : {}", HttpStatus.OK);
		return new ResponseEntity<>(this.loginService.setNewPassword(email,password,type),HttpStatus.OK);
	}
	
	
	
	@PostMapping("/change-password")
	public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest passwordRequest) throws Exception{
		
		log.info("change password : {}",passwordRequest);
		return new ResponseEntity<>(this.loginService.changePassword(passwordRequest),HttpStatus.OK);
	}

	
	
	@PostMapping("/forget-password")
	public ResponseEntity<String> forgetPassword(@RequestParam String email ,@RequestParam (required = false)String type)throws Exception{
		
		log.info("forget password : {}",email);
		return new ResponseEntity<>(this.loginService.forgetPassword(email,type),HttpStatus.OK);
	}
	
	
	
	@PostMapping("/verify-otp")
	public ResponseEntity<String> verifyOtp(@RequestParam ("email") String email, @RequestParam ("otp")String otp) {
		log.info("verify otp  email : {} : otp : {}",email,otp );
		return new ResponseEntity<>(this.loginService.verifyOtp(email, otp),HttpStatus.OK);
		
	}
	
	@PostMapping("/verify-password")
	public ResponseEntity<String> verifyPassword(@RequestParam ("password") String password ,@RequestParam ("id") UUID id) {
		log.info("verify password : {} : by id : {}",password,id );
		return new ResponseEntity<>(this.loginService.verifyPassword(password, id),HttpStatus.OK);
	}
	
	


}