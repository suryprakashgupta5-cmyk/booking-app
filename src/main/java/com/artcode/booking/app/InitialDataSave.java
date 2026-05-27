package com.artcode.booking.app;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.artcode.booking.app.constant.TypeConstant;
import com.artcode.booking.app.security.PasswordUtil;
import com.artcode.booking.app.smtp.setting.SmtpSetting;
import com.artcode.booking.app.smtp.setting.SmtpSettingRepository;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.user.UserRepository;






@Component
public class InitialDataSave implements ApplicationRunner{
	
public static final Logger	logger	= LoggerFactory.getLogger(InitialDataSave.class);
	
	
	
	@Autowired
	private UserRepository usersRepository;
	
	@Autowired
	private SmtpSettingRepository smtpSettingRepository;
	




	@Override
	public void run(ApplicationArguments args) throws Exception {
		// TODO Auto-generated method stub
		saveAdmin();
		emailCredential();
	
	}
	
	 private void saveAdmin() {
		 List<User> users = (List<User>) usersRepository.findAll();
		 if(users == null || users.isEmpty() ) {
			 User user = new User();
			 user.setId(UUID.fromString("2129e98e-2772-4e9c-87bb-66f131699ff8"));
			// user.setName("Admin");
			 user.setFirstName("admin");
			// user.setUserName("admin");
			 user.setEmail("admin@gmail.com");
			 user.setMobileNo((String)"1234567890");
			 user.setPassword(PasswordUtil.getPasswordHash("123"));
			 user.setType(TypeConstant.ADMIN.value());
			 user.setDeleted(false);
			 user.setActiveStatus("ACTIVE");
			
			
			 usersRepository.save(user);
		 } 

	 }
	 
	 

	 
	 private void emailCredential() {
		 List<SmtpSetting> users = (List<SmtpSetting>) smtpSettingRepository.findAll();
		 if(users == null || users.isEmpty()) {
			 SmtpSetting smtpSetting = new SmtpSetting();
			 smtpSetting.setId(UUID.randomUUID());
			 smtpSetting.setEmail("swarnsdorf@gmail.com");
			 smtpSetting.setSmtp("smtp.gmail.com");
			 smtpSetting.setPort("587");
			 smtpSetting.setPassword("gbsk wocy dovl oksy");
			 smtpSettingRepository.save(smtpSetting);
		 } 

	 }
	 

	 
	 
	 
	 
	 }
