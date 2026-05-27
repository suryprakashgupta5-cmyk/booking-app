package com.artcode.booking.app.swimming.description;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;


@RestController
@RequestMapping(RequestMappingConstant.SWIMMING_DESCRIPTION)
public class SwimmingDescriptionController {
	
	@Autowired
	SwimmingDescriptionService service;
	
	private static final Logger log = LoggerFactory.getLogger(SwimmingDescriptionController.class);

	@PostMapping("/save")
	public ResponseEntity<String>saveAndUpdate(@RequestBody SwimmingDescriptionDto request){
		log.info("save swimming description request : {}", request);
		return new ResponseEntity<String>(this.service.saveAndUpdate(request) , HttpStatus.OK);
	}
	
	@GetMapping("/find-by-id")
	public ResponseEntity<String>findById(@RequestParam UUID id){
		log.info("find swimming description us by id : {}", id);
		return new ResponseEntity<String>(this.service.getById(id) , HttpStatus.OK);
	}

	
	@GetMapping("/get-all")
	public ResponseEntity<String>getAll()throws Exception{
				log.info("get all swimming description us list");
				return new ResponseEntity<String>(this.service.getAll(),HttpStatus.OK);
		
	}


}
