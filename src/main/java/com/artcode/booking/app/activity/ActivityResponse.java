package com.artcode.booking.app.activity;


import java.util.UUID;



import jakarta.persistence.Column;

import lombok.Data;

@Data
public class ActivityResponse {
	
	
	private UUID id;
	
	
	private String activity;
	
	
	private String thumbnail;
	
	private String description;

}
