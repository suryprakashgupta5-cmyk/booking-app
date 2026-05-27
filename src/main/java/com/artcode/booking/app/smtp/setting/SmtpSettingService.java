package com.artcode.booking.app.smtp.setting;

import java.util.UUID;

public interface SmtpSettingService {
	
	public String saveEmailConfiguration(SmtpSettingDto dto);
	
	public String getEmailConfiguration(UUID id);
	
	public String getAllEmailConfiguration() ;

}
