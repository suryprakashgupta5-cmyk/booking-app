package com.artcode.booking.app.utils;


import java.io.FileNotFoundException;
import java.util.List;
import java.util.Properties;


import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.smtp.setting.SmtpSetting;
import com.artcode.booking.app.smtp.setting.SmtpSettingRepository;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JavaMail {
	
	
	private final  SmtpSettingRepository repository;
	

	
	
	
	public JavaMail(SmtpSettingRepository repository) {
		super();
		this.repository = repository;
	}



	public void sendMail(String subject, String recipient, String body, MultipartFile[] attachments) throws Exception {
	    System.out.println("Inside");
		List<SmtpSetting> emailConfigurations = repository.findAll();
	    if (emailConfigurations.isEmpty()) {
	        throw new IllegalArgumentException("No SMTP settings configured.");
	    }

	    final String myAccountEmail = emailConfigurations.get(0).getEmail();
	    final String password = emailConfigurations.get(0).getPassword();
	    final String smtpHost = emailConfigurations.get(0).getSmtp();
	    final String port = emailConfigurations.get(0).getPort();

	    Properties properties = new Properties();
	    properties.put("mail.smtp.auth", "true");
	    properties.put("mail.smtp.starttls.enable", "true");
	//    properties.put("mail.smtp.starttls.required", "true");
	    properties.put("mail.smtp.ssl.trust", "smtp.gmail.com");
	    properties.put("mail.smtp.host", emailConfigurations.get(0).getSmtp());
	    properties.put("mail.smtp.port", emailConfigurations.get(0).getPort());

	    // Optional: Enable debug logging for JavaMail
	    properties.put("mail.debug", "true");

	    Session session = Session.getInstance(properties, new Authenticator() {
	        @Override
	        protected PasswordAuthentication getPasswordAuthentication() {
	            return new PasswordAuthentication(myAccountEmail, password);
	        }
	    });

	    MimeMessage message = new MimeMessage(session);
	    MimeMessageHelper messageHelper = new MimeMessageHelper(message, true, "UTF-8");

	    messageHelper.setFrom(myAccountEmail);
//	    messageHelper.setTo("abhijeet.mane73@gmail.com");
	    messageHelper.setTo(recipient);
	    messageHelper.setSubject(subject);
	    messageHelper.setText(body, true); // Set email body (HTML enabled)

	    // Add attachments if present
	    if (attachments != null) {
	        for (MultipartFile multipartFile : attachments) {
	            if (multipartFile != null && !multipartFile.isEmpty()) {
	                messageHelper.addAttachment(multipartFile.getOriginalFilename(), multipartFile);
	            }
	        }
	    }

	    // Send the email
	    Transport.send(message);
	    log.info("Message Sent successfully");
	    System.out.println("Email Body:\n" + body);
	}

	
	
	public void sendLogoMail(String subject, String recipient, String body, MultipartFile[] attachments) throws Exception {
	    List<SmtpSetting> emailConfigurations = repository.findAll();
	    if (emailConfigurations.isEmpty()) {
	        throw new IllegalArgumentException("No SMTP settings configured.");
	    }

	    final String myAccountEmail = emailConfigurations.get(0).getEmail();
	    final String password = emailConfigurations.get(0).getPassword();
	    final String smtpHost = emailConfigurations.get(0).getSmtp();
	    final String port = emailConfigurations.get(0).getPort();

	    Properties properties = new Properties();
	    properties.put("mail.smtp.auth", "true");
	    properties.put("mail.smtp.starttls.enable", "true");
	    properties.put("mail.smtp.ssl.trust", smtpHost);
	    properties.put("mail.smtp.host", smtpHost);
	    properties.put("mail.smtp.port", port);
	    properties.put("mail.debug", "true");

	    Session session = Session.getInstance(properties, new Authenticator() {
	        @Override
	        protected PasswordAuthentication getPasswordAuthentication() {
	            return new PasswordAuthentication(myAccountEmail, password);
	        }
	    });

	    MimeMessage message = new MimeMessage(session);
	    MimeMessageHelper messageHelper = new MimeMessageHelper(message, true, "UTF-8");

	    messageHelper.setFrom(myAccountEmail);
	    messageHelper.setTo(recipient);
	    messageHelper.setSubject(subject);
	    messageHelper.setText(body, true); // HTML body

	    //  Add inline image (logo)
//	    File inlineImage = new File("src/main/resources/static/Image/logo.png");
	   
	    Resource inlineImage = new ClassPathResource("logo.png");
		
		 if (!inlineImage.exists()) {
		        throw new FileNotFoundException("Inline image not found: " + inlineImage);
		    }
	    
	    messageHelper.addInline("logoImage", inlineImage); // 'logoImage' matches cid in HTML

	    //  Add attachments (optional)
	    if (attachments != null) {
	        for (MultipartFile multipartFile : attachments) {
	            if (multipartFile != null && !multipartFile.isEmpty()) {
	                messageHelper.addAttachment(multipartFile.getOriginalFilename(), multipartFile);
	            }
	        }
	    }

	    //  Send email
	    Transport.send(message);
	    log.info("Message sent successfully");
	}


	
	
	
	
	
	
	
	

	private   MimeMessage prepareMessage(Session session,String from,String to,String subject,String body) {
		MimeMessage message = new MimeMessage(session);
	    try {
	        message.setFrom(new InternetAddress(from));
	        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
	        message.setSubject(subject);
	        message.setText(body);
	        return message;
	    } catch (AddressException e) {
	    	log.error("Message not Sent to : {}",to);
	        e.printStackTrace();
	    } catch (Exception e) {
	    	log.error("Message not Sent to : {}",to);
	        e.printStackTrace();
	    }
	    return null;
	}

}
