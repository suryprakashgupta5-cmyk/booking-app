package com.artcode.booking.app.user;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.constant.RequestMappingConstant;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;



@RestController
@RequestMapping(RequestMappingConstant.USER)
public class UserController {
	
	@Autowired
	UserService userService;
	
	
	private static final Logger log = LoggerFactory.getLogger(UserController.class);

	
	@PostMapping(value = "/register-user", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String> registerUser( //@RequestBody UserRequest request,
			@RequestParam String UserRequestJson,
			@RequestParam ( required   = false) MultipartFile  profilePic)  throws Exception {
		log.info("register user request : {}",UserRequestJson.toString());	
		ObjectMapper mapper = new ObjectMapper(); 
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		UserRequest requests = mapper.readValue(UserRequestJson, UserRequest.class);
		return new ResponseEntity<String>(this.userService.registerUser(requests,profilePic),HttpStatus.OK);
		
	}
	
	@PostMapping(value = "/register-user-v1", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String> registerUserV1( //@RequestBody UserRequest request,
			@RequestParam String UserRequestJson,
			@RequestParam ( required   = false) MultipartFile  profilePic)  throws Exception {
		log.info("register user request : {}",UserRequestJson.toString());	
		ObjectMapper mapper = new ObjectMapper(); 
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		UserRequest requests = mapper.readValue(UserRequestJson, UserRequest.class);
		return new ResponseEntity<String>(this.userService.registerUserV1(requests,profilePic),HttpStatus.OK);
		
	}
	
	@GetMapping("get-user-by-id")
	public ResponseEntity<String> getById (@RequestParam  UUID id) {
		log.info("Get user response by id : {}");
		return new ResponseEntity<String>(this.userService.getById(id),HttpStatus.OK);
	}
	
	@PutMapping(value = "/update-user-by-id", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String>  update ( @RequestParam  UUID id ,
			//@RequestBody UserRequest request,
			@RequestParam String UserRequestJson,
			@RequestParam ( required   = false) MultipartFile  profilePic)throws IOException,  Exception {
		log.info("User update request : {} by id : {}",UserRequestJson.toString(),id);
		ObjectMapper mapper = new ObjectMapper(); 
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		UserRequest requests = mapper.readValue(UserRequestJson, UserRequest.class);
		return new ResponseEntity<String>(this.userService.update(id, requests, profilePic),HttpStatus.OK);
	}
	
	@PutMapping(value = "/update-user-by-id-v1", consumes = { "multipart/form-data" }, produces = {"application/json" })
	public ResponseEntity<String>  updatev1 ( @RequestParam  UUID id ,
			//@RequestBody UserRequest request,
			@RequestParam String UserRequestJson,
			@RequestParam ( required   = false) MultipartFile  profilePic)throws IOException,  Exception {
		log.info("User update request : {} by id : {}",UserRequestJson.toString(),id);
		ObjectMapper mapper = new ObjectMapper(); 
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		UserRequest requests = mapper.readValue(UserRequestJson, UserRequest.class);
		return new ResponseEntity<String>(this.userService.updatev1(id, requests, profilePic),HttpStatus.OK);
	}
	
	@GetMapping("/get-all-user")
	public ResponseEntity<String> getAllUser(@RequestParam( defaultValue = "0") int pageNo,
			@RequestParam( defaultValue = "10") int pageSize,
			@RequestParam( defaultValue = "createdAt") String sortBy,
			@RequestParam( defaultValue = "Desc") String sortOrder,
			@RequestParam( required   = false) String searchTerm,
			@RequestParam( required   = false) String status,
			@RequestParam( required   = false) String type
			) {
		log.info("get all user list");
		return new ResponseEntity<String>(this.userService.getAllUser(pageNo, pageSize, sortBy, sortOrder, searchTerm,status,type),HttpStatus.OK);
		
	}
	
	@PutMapping("/update-user-status")
	public ResponseEntity<String> updateUserStatus(@RequestParam  UUID  id, @RequestParam   String  status) {
		log.info("update user status by id : {}",id,status);
		return new ResponseEntity<String>(this.userService.updateUserStatus(id, status),HttpStatus.OK);

	}
	
	@PutMapping("/update-rating-by-userId")
	public ResponseEntity<String> updateRatingByUserId(@RequestParam  UUID userId,@RequestParam  String rating) {
		log.info("update rating by userId : {} and rating : {}",userId,rating);
		return new ResponseEntity<String>(this.userService.updateRatingByUserId(userId, rating),HttpStatus.OK);
	}
	
	@PutMapping("/delete-account")
	public ResponseEntity<String> deleteAccount (@RequestParam UUID id) {
		log.info("delete account by id : {}",id);
		return new ResponseEntity<String>(userService.deleteAcount(id),HttpStatus.OK);
		
	}
	
	@PostMapping("/save-sub-admin")
	public ResponseEntity<String> saveSubAdmin(@RequestBody UserRequest request) {
		log.info("save sub-admin request");
		return new ResponseEntity<String>(userService.saveSubAdmin(request),HttpStatus.OK);
		
	}
	
	@PostMapping("/sub-admin-user-save")
	public ResponseEntity<String>subAdminUserSave(@RequestBody SubAdminUserRequest request) {
		log.info("save user request : {}",request);
		return new ResponseEntity<String>(userService.subAdminUserSave(request),HttpStatus.OK);
		
	}
	
	@GetMapping("/get-all-user-list")
	public ResponseEntity<String>getAllUserList() {
	log.info("get all user list response");	
	return new ResponseEntity<String>(userService.getAllUserList(),HttpStatus.OK);
	}
	
	@PutMapping("/delete-firebase-token-by-userId")
	public ResponseEntity<String>deleteFirebaseToken(@RequestParam UUID id) {
		log.info("delete firebase token by userId : {}",id);	
		return new ResponseEntity<String>(userService.deleteFirebaseToken(id),HttpStatus.OK);
	}
	


}
