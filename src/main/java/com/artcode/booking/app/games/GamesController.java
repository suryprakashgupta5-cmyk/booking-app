package com.artcode.booking.app.games;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.constant.RequestMappingConstant;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.messaging.FirebaseMessagingException;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping(RequestMappingConstant.GAMES)
public class GamesController {
	
	
	private static final Logger log = LoggerFactory.getLogger(GamesController.class);
	
	@Autowired
	private GamesService service;
	
	@PostMapping(value = "/save-update-games", consumes = { "multipart/form-data" }, produces = {"application/json" })
	@Operation(summary = "save and updae activity")
	ResponseEntity<String> saveAndUpdate( /* @RequestBody GamesRequest request, */
			@RequestParam  String GamesRequestJson,
			@RequestParam(required = false)MultipartFile thumbnail ,
			@RequestParam( required = false) MultipartFile images[]
					)throws IOException, FirebaseMessagingException{
		log.info("save and update games request : {}",GamesRequestJson.toString());
		ObjectMapper mapper = new ObjectMapper();
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		GamesRequest requests = mapper.readValue(GamesRequestJson, GamesRequest.class);
		return new ResponseEntity<String>(this.service.saveAndUpdate(requests,thumbnail, images),HttpStatus.OK);
	}
	


	 
	@PutMapping(value ="/update-booked-games", consumes = { "multipart/form-data" }, produces = {"application/json" })
	ResponseEntity<String> updateBookedGames( /* @RequestBody BookedGamesRequest request, */
			@RequestParam  String  BookedGamesRequestJson, 
			@RequestParam(required = false) MultipartFile  thumbnailImage) throws IOException {
		log.info("update booked games");
		ObjectMapper mapper = new ObjectMapper();
		mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		BookedGamesRequest requests = mapper.readValue(BookedGamesRequestJson, BookedGamesRequest.class);
		return new ResponseEntity<String>(this.service.updateBookedGames(requests, thumbnailImage),HttpStatus.OK);

		
	}

		
	
	 @GetMapping("/get-by-id")
	ResponseEntity<String> findById(@RequestParam  UUID id) {
		log.info("get games by id : {}",id);
		return new ResponseEntity<String>(this.service.findById(id),HttpStatus.OK);
		 
	 }
	 
	 @DeleteMapping("delete-by-id")
	ResponseEntity<String> delete(@RequestParam  UUID id) {
		log.info("delete games by id : {}",id);
		return new ResponseEntity<String>(this.service.delete(id),HttpStatus.OK);
	 }
	 
	 @GetMapping("/get-all")
	ResponseEntity<String> getAll(@RequestParam(defaultValue = "0") int pageNo,
			@RequestParam( defaultValue = "10") int pageSize,
			@RequestParam( defaultValue = "createdAt") String sortBy,
			@RequestParam( defaultValue = "Desc") String sortOrder,
			
			@RequestParam( required = false) String status,
		//	@RequestParam(name = "type",  required = false) String type,
		//	@RequestParam(name = "gameStatus",  required = false) String gameStatus,
			@RequestParam(required = false) @DateTimeFormat (pattern = "dd-MM-yyyy") LocalDate fromDate, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate toDate,
			@RequestParam(required   = false) String searchTerm) {
		log.info("get all games");
		return new ResponseEntity<String>(this.service.getAll(pageNo, pageSize, sortBy, sortOrder, status, fromDate, toDate,searchTerm),HttpStatus.OK);
		 
	 }
	 

		@DeleteMapping("/delete-games-image")
		public ResponseEntity<String> deleteGamesImage(@RequestParam List<UUID>  ids) {
			log.info("games image delete by id : {}", ids.toString());
			return new ResponseEntity<String>(this.service.deleteGamesImage(ids),HttpStatus.OK);
		}
		
		
		
		@GetMapping("/get-all-occurance-by-gameId")
		public ResponseEntity<String>  getAllOccuranceByGameId(@RequestParam UUID gameId) {
			log.info("get all occurance by gameId : {} ",gameId );
			return new ResponseEntity<String>(this.service.getAllOccuranceByGameId(gameId),HttpStatus.OK);
		}
		
		@PutMapping("/cancel-occurance-by-ids")
		public ResponseEntity<String> cancelOccuranceByIds(@RequestParam List<UUID> occuranceIds) {
			log.info("cancel occurance by ids : {}",occuranceIds.toString());
			return new ResponseEntity<String>(this.service.cancelOccuranceByIds(occuranceIds),HttpStatus.OK);
			
		}
	
	


}
