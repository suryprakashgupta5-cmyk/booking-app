package com.artcode.booking.app.location;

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
@RequestMapping(RequestMappingConstant.LOCATION)
public class LocationController {
	
	private static final Logger log = LoggerFactory.getLogger(LocationController.class);

	@Autowired
	private LocationService service;
	
	@PostMapping("/save-and-update")
	public ResponseEntity<String> saveAndUpdate( @RequestBody LocationDto request){
		log.info("location save and update location : {}",request);
		return new ResponseEntity<String>(this.service.saveAndUpdate(request),HttpStatus.OK);
	}
	
	@GetMapping("/get-by-id")
	public ResponseEntity<String> getById( @RequestParam UUID id ){
		log.info("get location by id:{}",id);
		return new ResponseEntity<String>(this.service.getById(id),HttpStatus.OK);
		
	}
	
	@DeleteMapping("/delete-by-id")
	public ResponseEntity<String> delete(@RequestParam UUID id){
		log.info("delete location by id:{}",id);
		return new ResponseEntity<String>(this.service.delete(id),HttpStatus.OK);
	}
	
	@GetMapping("/get-all")
	public ResponseEntity<String> getAll(){
		log.info("get all location");
		return new ResponseEntity<String>(this.service.getAll(),HttpStatus.OK);
		
	}

}
