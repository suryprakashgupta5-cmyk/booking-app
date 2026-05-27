package com.artcode.booking.app.utils;


import java.util.Random;


import org.springframework.stereotype.Component;

@Component
public class FunctionUtils {
	

	public static String generateOtp(int len) {
		String numbers = "1234567890";
		// Using random method
		Random rndmMethod = new Random();
		char[] otp = new char[len];
		for (int i = 0; i < len; i++) {
			otp[i] = numbers.charAt(rndmMethod.nextInt(numbers.length()));
		}
		return String.valueOf(otp);
	}
	
	public static String emailMsg(String otp , String name) {
	    String msg = "<html><div style=\"font-family: Helvetica,Arial,sans-serif;min-width:1000px;overflow:auto;line-height:2\">\r\n" + 
	            "  <div style=\"margin:50px auto;width:70%;padding:20px 0\">\r\n" + 
	            "    <div style=\"border-bottom:1px solid #eee\">\r\n" + 
	            "      <a href=\"\" style=\"font-size:1.4em;color: #00466a;text-decoration:none;font-weight:600\">Wellness</a>\r\n" + 
	            "    </div>\r\n" + 
	            "    <p style=\"font-size:1.1em\">Hi, " + name + ",</p>\r\n" + 
	            "    <p>Thank you for choosing Schloss Warnsdorf Privatklinik!. Use the following OTP to verify your details</p>\r\n" + 
	            "    <h2 style=\"background: #00466a;margin: 0 auto;width: max-content;padding: 0 10px;color: #fff;border-radius: 4px;\">" + otp + "</h2>\r\n" + 
	            "    <p style=\"font-size:0.9em;\">Regards,<br />Schloss Warnsdorf Privatklinik</p>\r\n" + 
	            "    <hr style=\"border:none;border-top:1px solid #eee\" />\r\n" + 
	            "    <div style=\"float:right;padding:8px 0;color:#aaa;font-size:0.8em;line-height:1;font-weight:300\">\r\n" + 
	            "      <p>Schloss Warnsdorf Privatklinik</p>\r\n" + 
	            "    </div>\r\n" + 
	            "  </div>\r\n" + 
	            "</div></html>";
	    return msg;
	} 
	
	public static String fullyBookedMsg(String activityName, String date, String time) {
	    String msg = "<html><div style=\"font-family: Helvetica,Arial,sans-serif;min-width:1000px;overflow:auto;line-height:2\">\r\n" + 
	            "  <div style=\"margin:50px auto;width:70%;padding:20px 0\">\r\n" + 
	            "    <div style=\"border-bottom:1px solid #eee\">\r\n" + 
	            "      <a href=\"\" style=\"font-size:1.4em;color: #00466a;text-decoration:none;font-weight:600\">Wellness Booking App</a>\r\n" + 
	            "    </div>\r\n" + 
	            "    <p style=\"font-size:1.1em\">Hello Admin,</p>\r\n" + 
	            "    <p>This is to inform you that all the seats for <b>" + activityName + "</b> scheduled on <b>" + date + "</b> at <b>" + time + "</b> have been fully booked.</p>\r\n" + 
	            "    <p>No further bookings can be made for this activity.</p>\r\n" + 
	            "    <p>You may schedule additional sessions to accommodate the demand.</p>\r\n" + 
	            "    <p style=\"font-size:0.9em;\">Regards,<br />Wellness Booking App</p>\r\n" + 
	            "    <hr style=\"border:none;border-top:1px solid #eee\" />\r\n" + 
	            "    <div style=\"float:right;padding:8px 0;color:#aaa;font-size:0.8em;line-height:1;font-weight:300\">\r\n" + 
	            "      <p>Wellness Booking App</p>\r\n" + 
	            "    </div>\r\n" + 
	            "  </div>\r\n" + 
	            "</div></html>";
	    return msg;
	}

	
	
	public static String emailMsgForGameStatus(String message, String name) {
	    String msg = "<html><div style=\"font-family: Helvetica,Arial,sans-serif;min-width:1000px;overflow:auto;line-height:2\">\r\n" +
	            "  <div style=\"margin:50px auto;width:70%;padding:20px 0\">\r\n" +
	            "    <div style=\"border-bottom:1px solid #eee\">\r\n" +
	            "      <a href=\"\" style=\"font-size:1.4em;color: #00466a;text-decoration:none;font-weight:600\">Schloss Warnsdorf Privatklinik</a>\r\n" +
	            "    </div>\r\n" +
	            "    <p style=\"font-size:1.1em\">Hi, " + name + ",</p>\r\n" +
	            "    <p>" + message + "</p>\r\n" +
	            "    <p style=\"font-size:0.9em;\">Regards,<br />Schloss Warnsdorf Privatklinik</p>\r\n" +
	            "    <hr style=\"border:none;border-top:1px solid #eee\" />\r\n" +
	            "    <div style=\"float:right;padding:8px 0;color:#aaa;font-size:0.8em;line-height:1;font-weight:300\">\r\n" +
	            "      <p>Schloss Warnsdorf Privatklinik</p>\r\n" +
	            "    </div>\r\n" +
	            "  </div>\r\n" +
	            "</div></html>";
	    return msg;
	}



	public String generateUserNameOrPassword(int len) {
		String numbers = "1234567890ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		// Using random method
		Random rndmMethod = new Random();
		char[] otp = new char[len];
		for (int i = 0; i < len; i++) {
			otp[i] = numbers.charAt(rndmMethod.nextInt(numbers.length()));
		}
	
		return String.valueOf(otp);
	}
	
	
	public static String emailText(String text) {
		String msg = "<html>"
				+ "<div style=\"font-family: Helvetica,Arial,sans-serif;min-width:1000px;overflow:auto;line-height:2\">\r\n" + 
				"  <p style=\"font-size:1.1em\">Hi,</p>\r\n" + 
				"     <p style=\"font-size:1.1em\">" +text+ "</p>\r\n" + 
				"    <p style=\"font-size:0.9em;\">Regards,<br/>Artcode School</p>\r\n" + 
				"   <hr style=\"border:none;border-top:1px solid #eee\" />\r\n" +    
				"  </div>\r\n" + 
				"</div></html>";
		return msg;
	}
	
	

	
	//#00466a
	public static String invitationMsg(String password, String email) {
	    String imageTag = "<img src='cid:logoImage' alt='Schloss Warnsdorf Privatklinik Logo' style='max-height: 60px;'/>";
	  //  String signInUrl = "http://wellnessapp.appdemo.in/#/auth/signin/cover";
	    String signInUrl ="https://app.schloss-warnsdorf.com/#/auth/signin/cover";
	    String msg = "<html>" +
	        "<div style=\"font-family: Helvetica, Arial, sans-serif; min-width: 320px; max-width: 1000px; margin: 0 auto; line-height: 1.5; color: #333;\">" +
	        "  <div style=\"margin: 30px auto; padding: 20px; background: #f9f9f9; border: 1px solid #ddd; border-radius: 8px;\">" +
	        "    <div style=\"border-bottom: 2px solid #97B583; padding-bottom: 10px; margin-bottom: 20px; text-align: center;\">" +
	                 imageTag +
	        "    </div>" +
	        "    <p style=\"font-size: 1.1em; margin: 0 0 10px;\">Hi,</p>" +
	        "    <p style=\"font-size: 1em; margin: 0 0 20px;\">Welcome to Schloss Warnsdorf Privatklinik. Use the following credentials to sign in:</p>" +
	        "    <p style=\"font-size: 1em; margin: 10px 0;\"><strong>Url:</strong> " +
	                 "<a href='" + signInUrl + "' style='color:#97B583; text-decoration:none;' target='_blank'>" +
	                 signInUrl + "</a></p>" +
	        "    <p style=\"font-size: 1em; margin: 10px 0;\"><strong>Email:</strong> " + email + "</p>" +
	        "    <p style=\"font-size: 1em; margin: 10px 0;\"><strong>Password:</strong> " + password + "</p>" +
	        "    <p style=\"font-size: 0.9em; color: #555;\">Regards,<br>Schloss Warnsdorf Privatklinik</p>" +
	        "    <hr style=\"border: none; border-top: 1px solid #90ee90; margin: 20px 0;\">" +
	        "    <div style=\"text-align: center; font-size: 0.8em; color: #aaa;\">" +
	        "      <p>Schloss Warnsdorf Privatklinik</p>" +
	        "    </div>" +
	        "  </div>" +
	        "</div>" +
	        "</html>";

	    return msg;
	}


	
	


	
	
}


