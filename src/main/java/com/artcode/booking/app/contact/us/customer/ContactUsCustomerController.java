package com.artcode.booking.app.contact.us.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;



@RestController
@RequestMapping(RequestMappingConstant.CONTACT_US_CUSTOMER)
public class ContactUsCustomerController {
	
	@Autowired
	ContactUsCustomerService service;
	
	private static final Logger log = LoggerFactory.getLogger(ContactUsCustomerController.class);
	
	
	@PostMapping("/save-contact-us")
	public ResponseEntity<String>save(@RequestBody ContactUsCustomerDto request){
		log.info("save contact us request : {}", request);
		return new ResponseEntity<String>(this.service.saveContactUs(request), HttpStatus.OK);
	}

}
