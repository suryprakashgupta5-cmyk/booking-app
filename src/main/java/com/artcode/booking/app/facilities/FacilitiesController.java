package com.artcode.booking.app.facilities;

import java.io.IOException;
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
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.constant.RequestMappingConstant;
import com.artcode.booking.app.games.GamesRequest;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
@RestController
@RequestMapping(RequestMappingConstant.FACILITIES)
public class FacilitiesController {
	
	private static final Logger log = LoggerFactory.getLogger(FacilitiesController.class);

	@Autowired
	FacilitiesService service;

	
	@PostMapping(value = "/save", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String> save(/* @RequestBody FacilitiesDto request, */
			@RequestParam  String facilitiesRequestJson,
			@RequestParam( required = false) MultipartFile images[]) throws IOException{
		log.info("save facilities request : {}",facilitiesRequestJson.toString());
		ObjectMapper mapper = new ObjectMapper();
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		FacilitiesDto requests = mapper.readValue(facilitiesRequestJson, FacilitiesDto.class);
		return new ResponseEntity<String>(this.service.save(requests,images),HttpStatus.OK);
	}
	
	@GetMapping("/get-by-id")
	public ResponseEntity<String> getById(@RequestParam UUID id) {
		log.info("fet facilities by id : {}",id);
		return new ResponseEntity<String>(this.service.getById(id),HttpStatus.OK);
		
	}
	
	@GetMapping("/get-all")
	public ResponseEntity<String> getAll(@RequestParam(defaultValue = "0") int pageNo,
			@RequestParam( defaultValue = "10") int pageSize,
			@RequestParam( defaultValue = "updatedAt") String sortBy,
			@RequestParam( defaultValue = "Desc") String sortOrder,
			@RequestParam(defaultValue = "0") int isPagination) {
		log.info("get all facilities ");
		return new ResponseEntity<String>(this.service.getAll(pageNo, pageSize, sortBy, sortOrder, isPagination),HttpStatus.OK);
	}
	
	@DeleteMapping("/delete")
	public ResponseEntity<String> delete(@RequestParam UUID id) {
		log.info("delete facilities by id : {} ",id);
		return new ResponseEntity<String>(this.service.delete(id),HttpStatus.OK);
		
	}
	
	
	@DeleteMapping("/delete-facilities-image")
	public ResponseEntity<String> deleteFacilitiesImage(@RequestParam UUID id) {
		log.info("delete facilities image by id : {} ",id);
		return new ResponseEntity<String>(this.service.deleteFacilitiesImage(id),HttpStatus.OK);

		
	}

}
