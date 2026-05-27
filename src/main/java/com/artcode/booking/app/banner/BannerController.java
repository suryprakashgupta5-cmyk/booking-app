package com.artcode.booking.app.banner;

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
@RequestMapping(RequestMappingConstant.BANNER)
public class BannerController {
	
	
	private static final Logger log = LoggerFactory.getLogger(BannerController.class);
	
	@Autowired
	BannerService service;

	
	@PostMapping(value = "/save-update-blod", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String> saveAndUpdate(@RequestParam ("BannerRequestJson")String BannerRequestJson,
			// @RequestBody BannerRequest request,
			@RequestParam(name = "images", required = false) MultipartFile image)throws IOException{{
				log.info("save and update request",BannerRequestJson.toString());
		ObjectMapper mapper = new ObjectMapper(); 
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		BannerRequest requests = mapper.readValue(BannerRequestJson, BannerRequest.class);
		return new ResponseEntity<String>(this.service.saveAndUpdate(requests, image),HttpStatus.OK);
			}
	}
	
	
	
	@GetMapping("/get-by-id")
	public ResponseEntity<String> getById(@RequestParam ("id") UUID id) {
		log.info("get blog by id : {}",id);
		return new ResponseEntity<String>(this.service.getById(id),HttpStatus.OK);
	}
	
	@GetMapping("/get-all")
	public ResponseEntity<String> getAll(@RequestParam(name = "pageNo", defaultValue = "0") int pageNo,
			@RequestParam(name = "pageSize", defaultValue = "10") int pageSize,
			@RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
			@RequestParam(name = "sortOrder", defaultValue = "Desc") String sortOrder) {
		log.info("get all blog list");
		return new ResponseEntity<String>(this.service.getAll(pageNo, pageSize, sortBy, sortOrder),HttpStatus.OK);
	}
	
	@DeleteMapping("/delete-by/{id}")
	public ResponseEntity<String> delete(@PathVariable  ("id") UUID id) {
		log.info("delete blog  by id : {}",id);
		return new ResponseEntity<String>(this.service.delete(id),HttpStatus.OK);
	}

}
