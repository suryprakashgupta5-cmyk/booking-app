package com.artcode.booking.app.facilities;

import java.io.IOException;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public interface FacilitiesService {
	
	String save(FacilitiesDto request, MultipartFile[] images)throws IOException;
	
	String getById(UUID id);
	
	String getAll(int pageNo, int pageSize, String sortBy, String sortOrder, int isPagination);
	
	String delete(UUID id);
	
	String deleteFacilitiesImage(UUID id);
	
	

}
