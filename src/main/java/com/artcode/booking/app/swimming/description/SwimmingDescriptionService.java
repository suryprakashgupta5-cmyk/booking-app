package com.artcode.booking.app.swimming.description;

import java.util.UUID;

public interface SwimmingDescriptionService {
	
	String saveAndUpdate(SwimmingDescriptionDto request);
	
	String getById(UUID id);
	
	String getAll();
	
	
	

}
