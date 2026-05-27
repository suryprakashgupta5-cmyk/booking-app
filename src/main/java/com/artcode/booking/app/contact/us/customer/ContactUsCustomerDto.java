package com.artcode.booking.app.contact.us.customer;


import java.util.UUID;

import lombok.Data;

@Data
public class ContactUsCustomerDto {
	

	
	private UUID userId;
	
	private String name;
	
	
	private String email;
	

	private String mobileNumber;
	
	
	private String description;

}
