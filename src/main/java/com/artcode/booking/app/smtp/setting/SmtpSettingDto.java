package com.artcode.booking.app.smtp.setting;


import java.util.UUID;


import lombok.Data;

@Data
public class SmtpSettingDto {
	
	private UUID id;
	
	private String email;
	
	private String smtp;
	
	private String port;
	
	private String password;
	
	

}
