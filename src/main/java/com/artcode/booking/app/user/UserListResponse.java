package com.artcode.booking.app.user;

import java.util.UUID;

import lombok.Data;

@Data
public class UserListResponse {
	
	private UUID id;
	
	private String name;

}
