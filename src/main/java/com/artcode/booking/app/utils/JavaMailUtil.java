/**
 * 
 */
package com.artcode.booking.app.utils;



import java.util.Properties;

import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;



import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

/**
 * @author Admin
 *https://stackoverflow.com/questions/72480275/is-there-a-work-around-google-disabling-less-secure-apps
 */
@Component
@Slf4j
public class JavaMailUtil {
public static void sendMail(String subject,String recepient,String body,MultipartFile[] attachments) throws Exception {
	System.out.println("Inside the send mail");
	final String myAccountEmail="artcode.developer@gmail.com";
	final String password="ziefhhldmhiempxa";
    
    Properties properties=new Properties();

    
    properties.put("mail.smtp.auth", "true");
    properties.put("mail.smtp.starttls.enable", "true");
    properties.put("mail.smtp.ssl.trust", "smtp.gmail.com");
    properties.put("mail.smtp.host", "smtp.gmail.com");
    properties.put("mail.smtp.port", "587");
 
    Session session=Session.getInstance(properties, new Authenticator() {
        @Override
        protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(myAccountEmail, password);
        }
    });
      
    MimeMessage message = prepareMessage(session,myAccountEmail,recepient, subject, body);
    MimeMessageHelper messageHelper = new MimeMessageHelper(message,true, "UTF-8");
    	 messageHelper.setFrom(myAccountEmail);
    	 messageHelper.setTo(recepient);
//    	 messageHelper.setTo("abhijeet.mane73@gmail.com");
    	 messageHelper.setSubject(subject); 
    	 
//    	 if (attachments == null ) {
//    		 messageHelper.setText(body,true);
//		}else {
//			 for (MultipartFile multipartFile : attachments) {
//				 messageHelper.setText(body,true);
//				 messageHelper.addAttachment(multipartFile.getOriginalFilename(), multipartFile);
//			 	}
//		}	 
    Transport.send(message);
    log.info("Message Sent successfully");
    
}

private static MimeMessage prepareMessage(Session session,String from,String to,String subject,String body) {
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