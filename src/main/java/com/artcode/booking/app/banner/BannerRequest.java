package com.artcode.booking.app.banner;

import java.util.UUID;

import lombok.Data;

@Data
public class BannerRequest {
	
	private UUID id;
	
	private String description;
	
	private String title;

}
