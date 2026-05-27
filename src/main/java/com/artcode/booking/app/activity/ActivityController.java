package com.artcode.booking.app.activity;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


import com.artcode.booking.app.constant.RequestMappingConstant;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;


@RestController
@RequestMapping(RequestMappingConstant.ACTIVITY)
public class ActivityController {
	
	
	private static final Logger log = LoggerFactory.getLogger(ActivityController.class);
	
	@Autowired
	private ActivityService service;

	
	@PostMapping(value = "/save-update-activity", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String> saveAndUpdate( // @RequestBody  ActivityRequest request,
			@RequestParam  String  ActivityRequestJson,
			@RequestParam(required = false) MultipartFile thumbnail)throws IOException{{
				log.info("save and update request",ActivityRequestJson.toString());
		ObjectMapper mapper = new ObjectMapper(); 
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		ActivityRequest requests = mapper.readValue(ActivityRequestJson, ActivityRequest.class);
		return new ResponseEntity<String>(this.service.saveAndUpdate(requests, thumbnail),HttpStatus.OK);
			}
	}
	
	
	
	@GetMapping("/get-by-id")
	public ResponseEntity<String> getById(@RequestParam  UUID id) {
		log.info("get activity by id : {}",id);
		
		return new ResponseEntity<String>(this.service.getById(id),HttpStatus.OK);
	}
	
	@GetMapping("/get-all")
	public ResponseEntity<String> getAll() {
		log.info("get all activity list");
		return new ResponseEntity<String>(this.service.getAll(),HttpStatus.OK);
	}
	
	@DeleteMapping("/delete-by/{id}")
	public ResponseEntity<String> delete(@PathVariable UUID id) {
		log.info("delete activity  by id : {}",id);
		return new ResponseEntity<String>(this.service.delete(id),HttpStatus.OK);
	}


}
