package com.artcode.booking.app.banner;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.utils.JsonUtils;
import com.artcode.booking.app.utils.UploadFile;





@Service
public class BannerServiceImpl implements BannerService {

	private final  BannerRepository repository;
	private final JsonUtils utils;
	private final UploadFile uploadFile;
	
	public BannerServiceImpl(BannerRepository repository, JsonUtils utils, UploadFile uploadFile) {
		super();
		this.repository = repository;
		this.utils = utils;
		this.uploadFile = uploadFile;
	}

	@Override
	public String saveAndUpdate(BannerRequest request, MultipartFile image) throws IOException {

		Banner blog;

	    // Check if it's an update or a new blog
	    if (request.getId() != null) {
	        // Update scenario
	        blog = repository.findById(request.getId()).orElse(new Banner());
	    } else {
	        // New blog scenario
	        blog = new Banner();
	        if (image == null) {
	            return utils.objectMapperError("Banner image is required");
	        }
	    }

	    // Set blog details
	    blog.setDescription(request.getDescription());
	    blog.setTitle(request.getTitle());

	    // Only upload and set the image if provided
	    if (image != null) {
	        blog.setImage(uploadFile.uploadFile(image, "BannerImage"));
	    }

	    // Save the blog
	    repository.save(blog);
	    return utils.objectMapperSuccess("Banner saved successfully");
	}

	
	

	@Override
	public String getById(UUID id) {
	    return repository.findById(id)
	        .map(blog -> {
	            BannerResponse response = new BannerResponse();
	            response.setId(blog.getId());
	            response.setDescription(blog.getDescription());
	            response.setImage(blog.getImage());
	            response.setBlogDate(blog.getCreatedAt().toLocalDate());
	            response.setTitle(blog.getTitle());
	            return utils.objectMapperSuccess(response, "Banner retrieved successfully");
	        })
	        .orElseGet(() -> utils.objectMapperError("Record not found"));
	}


	@Override
	public String getAll(int pageNo, int pageSize, String sortBy, String sortOrder) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize, Direction.fromString(sortOrder), sortBy);
	
	    List<Banner> page = repository.findByIsDeletedOrderByCreatedAtDesc(false);

	    // Transform each Blog to BlogResponse and collect into a list
	    List<BannerResponse> blogResponses = page.stream()
	        .map(blog -> {
	        	BannerResponse response = new BannerResponse();
	            response.setId(blog.getId());
	            response.setDescription(blog.getDescription());
	            response.setImage(blog.getImage());
	            response.setBlogDate(blog.getCreatedAt().toLocalDate());
	            response.setTitle(blog.getTitle());
	            return response;
	        })
	        .toList();

	   

	    return utils.objectMapperSuccess(blogResponses, "Banner retrieved successfully");
	}

	@Override
	public String delete(UUID id) {
		 return repository.findById(id)
			        .map(blog -> {
			        	blog.setDeleted(true);
			        	this.repository.save(blog);
			            return utils.objectMapperSuccess("Banner deleted successfully");
			        })
			        .orElseGet(() -> utils.objectMapperError("Record not found"));
	}

}
