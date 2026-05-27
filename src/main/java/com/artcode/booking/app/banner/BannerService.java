package com.artcode.booking.app.banner;

import java.io.IOException;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;



public interface BannerService {
	
	String saveAndUpdate(BannerRequest request , MultipartFile image)throws IOException;
	
	String getById(UUID id);
	
	String getAll(int pageNo, int pageSize, String sortBy, String sortOrder);
	
	String delete(UUID id);

}
