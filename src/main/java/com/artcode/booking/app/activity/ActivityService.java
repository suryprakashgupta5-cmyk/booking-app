package com.artcode.booking.app.activity;

import java.io.IOException;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public interface ActivityService {
	
	String saveAndUpdate(ActivityRequest request,MultipartFile thumbnail)throws IOException;
	
	String getById(UUID id);
	
	String delete (UUID id);
	
	String getAll();
	

}
