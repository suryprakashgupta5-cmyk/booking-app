package com.artcode.booking.app.swimming.report;

import java.time.LocalDate;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;


@RestController
@RequestMapping(RequestMappingConstant.SWIMMING_REPORT)
public class SwimmingReportController {
	
	private static final Logger log = LoggerFactory.getLogger(SwimmingReportController.class);
	
	
	@Autowired
	private SwimmingReportService service;

	
	@GetMapping("/get-swimming-report")
	ResponseEntity<String> getSwimmingReport(@RequestParam  @DateTimeFormat (pattern = "dd-MM-yyyy")  LocalDate date) {
		log.info("get swimming report : {}",date);
		return new ResponseEntity<String>(this.service.getSwimmingReport(date),HttpStatus.OK);
		 
	 }

}
