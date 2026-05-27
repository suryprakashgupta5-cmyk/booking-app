package com.artcode.booking.app.contact.us;

import java.util.UUID;



public interface ContactUsService {
	
	String save (ContactUsDto request);
		
		
	//String save1 (UUID id,String contactUs);
	 
	 String findById (UUID id);
	 
	 String delete (UUID id);
	 
	 String getAll ();
	
	

}
