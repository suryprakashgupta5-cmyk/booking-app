package com.artcode.booking.app.logo.image;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/logo")
public class LogoController {
	
	private final LogoService service;
	
	
	
	public LogoController(LogoService service) {
		super();
		this.service = service;
	}



	@PostMapping(value = "/save", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String> save(@RequestParam MultipartFile logo) throws IOException  {
		return new ResponseEntity<String>(this.service.save(logo),HttpStatus.OK);
		
		
	}

}
