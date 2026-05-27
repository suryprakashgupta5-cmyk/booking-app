package com.artcode.booking.app.contact.us;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;





@RestController
@RequestMapping(RequestMappingConstant.CONTACT_US)
public class ContactUsController {
	
	@Autowired
	ContactUsService service;
	
	private static final Logger log = LoggerFactory.getLogger(ContactUsController.class);
	
	@PostMapping("/save")
	public ResponseEntity<String>save(@RequestBody ContactUsDto request){
		log.info("save contact us request : {}", request);
		return new ResponseEntity<String>(this.service.save(request) , HttpStatus.OK);
	}
//	
//	@PostMapping("/save")
//	public ResponseEntity<String>save1(@RequestParam(required = false) UUID id, @RequestParam String contactUs) {
//		log.info("save cart request by id : {} and contactUs : {}", id,contactUs);
//		return new ResponseEntity<String>(this.service.save1(id, contactUs) , HttpStatus.OK);
//	}
	
	@GetMapping("/find-by-id")
	public ResponseEntity<String>findById(@RequestParam UUID id){
		log.info("find contact us by id : {}", id);
		return new ResponseEntity<String>(this.service.findById(id) , HttpStatus.OK);
	}
	
	@DeleteMapping("/delete-by-id")
	public ResponseEntity<String>deleteById(@RequestParam UUID id){
		log.info("delete contact us by id : {}", id);
		return new ResponseEntity<String>(this.service.delete(id) , HttpStatus.OK);
	}
	
	@GetMapping("/get-all-contact-us")
	public ResponseEntity<String>getAllUser()throws Exception{
				log.info("get all contact us list");
				return new ResponseEntity<String>(this.service.getAll(),HttpStatus.OK);
		
	}
	
	


}
