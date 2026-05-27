package com.artcode.booking.app.games;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;


import com.google.firebase.messaging.FirebaseMessagingException;

public interface GamesService {
	
	String saveAndUpdate(GamesRequest request,MultipartFile thumbnail,MultipartFile[] images)throws IOException, FirebaseMessagingException;
	 
	String findById(UUID id);
	 
	 String delete(UUID id);
	 
	 String getAll(int pageNo, int pageSize, String sortBy, String sortOrder, String status ,LocalDate fromDate,LocalDate toDate,String searchTerm);
	 
	 String deleteGamesImage(List<UUID> ids);
	 
	
	 
	 String getAllOccuranceByGameId(UUID gameId);
	 
	 String cancelOccuranceByIds(List<UUID> ids);
	 
	 String updateBookedGames(BookedGamesRequest request,MultipartFile thumbnailImage)throws IOException;

}
