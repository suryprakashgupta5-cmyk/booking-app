package com.artcode.booking.app.activity.report;

import java.time.LocalDate;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.artcode.booking.app.constant.RequestMappingConstant;


@RestController
@RequestMapping(RequestMappingConstant.ACTIVITY_REPORT)
public class ActivityReportController {
	
	private static final Logger log = LoggerFactory.getLogger(ActivityReportController.class);
	
	@Autowired
	ActivityService service;
	
	@GetMapping("/report")
	ResponseEntity<String> activityReport(@RequestParam(defaultValue = "0") int pageNo,
			@RequestParam( defaultValue = "10") int pageSize,
			@RequestParam( defaultValue = "createdAt") String sortBy,
			@RequestParam( defaultValue = "Desc") String sortOrder,
			@RequestParam( required = false) String searchTerm,
			@RequestParam( required = false) String status,
			@RequestParam(required = false) @DateTimeFormat (pattern = "dd-MM-yyyy") LocalDate startDate, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate endDate,
			@RequestParam( required = false) UUID activityId) {
		
		log.info("get activity report via : pageNo : {} pageSize: {} sortBy:{} sortOrder:{} searchTerm : {} status: {} startDate:{} endDate:{}"
				,pageNo,pageSize,sortBy,sortOrder,searchTerm,status,startDate,endDate);
		
		return new ResponseEntity<String>(this.service.activityReport(pageNo, pageSize, sortBy, sortOrder, searchTerm, status, startDate, endDate,activityId),HttpStatus.OK);

		}
	@GetMapping("/get-member-list")
	ResponseEntity<String> getMemberList( @RequestParam UUID occuranceId , @RequestParam String type){
		log.info("get member list by occuranceId : {} type : {}",occuranceId,type);
		return new ResponseEntity<String>(this.service.getMemberList(occuranceId, type),HttpStatus.OK);

	}
	
	@PutMapping("/change-activity-status")
	ResponseEntity<String>updateActivityStatus(@RequestParam UUID occuranceId,@RequestParam String status) {
		log.info("update activity status by occuranceId : {} status : {}",occuranceId,status);
		return new ResponseEntity<String>(this.service.updateActivityStatus(occuranceId, status),HttpStatus.OK);
	}

}
