package com.artcode.booking.app.games;

import java.util.UUID;

import lombok.Data;

@Data
public class BookedGamesRequest {
	
	private UUID id;
	
	private String description;
	
	private String thumbnail;

}
