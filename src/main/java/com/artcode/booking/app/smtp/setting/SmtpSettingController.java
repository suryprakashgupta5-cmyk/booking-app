package com.artcode.booking.app.smtp.setting;



import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;





@RestController
@RequestMapping(RequestMappingConstant.SMTP_SETTING)
public class SmtpSettingController {
	
	private static final Logger log = LoggerFactory.getLogger(SmtpSettingController.class);
	
	@Autowired
	SmtpSettingService service;
	
	@PostMapping("/save-smtp-configuration")
	public ResponseEntity<String>saveEmailConfiguration(@RequestBody SmtpSettingDto request){
		
		log.info("save and update request of mail configuration : {}",request);
		return new ResponseEntity<String>(service.saveEmailConfiguration(request),HttpStatus.OK);
	}
	
	@GetMapping("/get-email-configuration/{id}")
	public ResponseEntity<String>getEmailConfiguration(@PathVariable UUID id){
		
		log.info("get email configuration by id : {}", id);
		return new ResponseEntity<>(service.getEmailConfiguration(id),HttpStatus.OK);
	}

	@GetMapping("/email-configuration")
	public ResponseEntity<String>getAllEmailConfiguration() {
		log.info("Get All email configuration");
		return new ResponseEntity<>(service.getAllEmailConfiguration(),HttpStatus.OK);
	}

}
