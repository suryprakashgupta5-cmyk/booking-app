package com.artcode.booking.app.location;

import java.util.UUID;

public interface LocationService {
	
	String saveAndUpdate(LocationDto request);
	
	String getById(UUID id );
	
	String delete(UUID id);
	
	String getAll();

}
