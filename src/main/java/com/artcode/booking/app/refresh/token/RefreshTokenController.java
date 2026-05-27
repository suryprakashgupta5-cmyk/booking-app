package com.artcode.booking.app.refresh.token;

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
import com.artcode.booking.app.utils.JsonUtils;





@RestController
@RequestMapping(RequestMappingConstant.REFRESH_TOKEN)
public class RefreshTokenController {
	
	
	private static final Logger log = LoggerFactory.getLogger(RefreshTokenController.class);

	@Autowired
	private RefreshTokenService service;
	
	
	
	@Autowired
	JsonUtils utils;
	

	
	@PostMapping("/refreshtoken")
	public ResponseEntity<?> refreshtoken(@RequestBody RefreshTokenRequest request) {
	  log.info("refresh token request : {}",request);
	  return new ResponseEntity<>(service.refreshtoken(request),HttpStatus.OK);
	}


}
