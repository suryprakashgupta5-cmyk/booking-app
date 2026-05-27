package com.artcode.booking.app.facilities;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.facilities.image.FacilitiesImage;
import com.artcode.booking.app.facilities.image.FacilitiesImageRepository;
import com.artcode.booking.app.facilities.image.FacilitiesImageResponse;

import com.artcode.booking.app.utils.JsonUtils;
import com.artcode.booking.app.utils.UploadFile;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FacilitiesServiceImpl implements FacilitiesService{
	
	
	private final FacilitiesRepository repository;
	
	private final FacilitiesImageRepository facilitiesImageRepository;

	private final UploadFile uploadFile ;
 
	private final JsonUtils utils;
	
	

	
	@Override
	public String save(FacilitiesDto request, MultipartFile[] images)throws IOException {
		
		Facilities facilities = null;
		if(request.getId() != null) {
			facilities = this.repository.findById(request.getId()).orElseThrow();
		}else {
			facilities = new Facilities();
		}
		
		facilities.setTitle(request.getTitle());
		facilities.setDescription(request.getDescription());
//		facilities.setStartTime(request.getStartTime());
//		facilities.setEndTime(request.getEndTime());
		this.repository.save(facilities);
		saveFacilitiesImages(images, facilities);
		return utils.objectMapperSuccess("Facilities saved successfully");

		
		
	}
	
	private void saveFacilitiesImages(MultipartFile[] images, Facilities facilities ) throws IOException {
	    if (images == null || images.length == 0) {
	        return;
	    }
	    
	    List<FacilitiesImage> imagesList = Arrays.stream(images)
	        .filter(Objects::nonNull)
	        .map(file -> {
	        	FacilitiesImage gameImage = new FacilitiesImage();
	            try {
	                gameImage.setImage(uploadFile.uploadFile(file, "facilitiesImages"));
	            } catch (IOException e) {
	                throw new RuntimeException("Image upload failed", e);
	            }
	            gameImage.setFacilities(facilities);
	            return gameImage;
	        })
	        .collect(Collectors.toList());

	    facilitiesImageRepository.saveAll(imagesList);
	}

	@Override
	public String getById(UUID id) {
		// TODO Auto-generated method stub
		Optional<Facilities> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Facilities facilities = optional.get();
			FacilitiesDto dto = getFacilitiesResponse(facilities);
			return utils.objectMapperSuccess(dto, "get facilities by id successfully");
			
		}
		
		return utils.objectMapperError("Record not found");
	}
	
	FacilitiesDto getFacilitiesResponse(Facilities facilities){
		FacilitiesDto dto = new FacilitiesDto();
		dto.setId(facilities.getId());
		dto.setDescription(facilities.getDescription());
		dto.setTitle(facilities.getTitle());
//		dto.setStartTime(facilities.getStartTime());
//		dto.setEndTime(facilities.getEndTime());
		List<FacilitiesImage> facilitiesImages = this.facilitiesImageRepository.findByFacilitiesId(facilities.getId());
		List<FacilitiesImageResponse> facilitiesImageResponses = facilitiesImages.stream()
				.map(r->{
					FacilitiesImageResponse response = new FacilitiesImageResponse();
					response.setId(r.getId());
					response.setImage(r.getImage());
					return response;
				}).collect(Collectors.toList());
		dto.setFacilitiesImageResponses(facilitiesImageResponses);
		return dto;
	}
	
	
	@Override
	public String getAll(int pageNo, int pageSize, String sortBy, String sortOrder, int isPagination) {
		// TODO Auto-generated method stub
		if (isPagination > 0) {
			 Pageable pageable = PageRequest.of(pageNo, pageSize, Direction.fromString(sortOrder), sortBy);
		        Page<Facilities> page = this.repository.findAllByOrderByUpdatedAtDesc(pageable);
		        Page<FacilitiesDto> responsePage = page.map(this::getFacilitiesResponse);
		        return utils.objectMapperSuccess(responsePage, "get history by userId");
			
		}else {
			  List<Facilities> bookings = this.repository.findAllByOrderByUpdatedAtDesc();
			  List<FacilitiesDto> responseList = bookings.stream()
			            .map(this::getFacilitiesResponse)
			            .collect(Collectors.toList());

			    return utils.objectMapperSuccess(responseList, "get history by userId");
		}
		
	}

	@Override
	public String delete(UUID id) {
		// TODO Auto-generated method stub
		
		List<FacilitiesImage> facilitiesImages = this.facilitiesImageRepository.findByFacilitiesId(id);
		if(!facilitiesImages.isEmpty()) {
			facilitiesImageRepository.deleteAll(facilitiesImages);

		}
		this.repository.deleteById(id);
		return utils.objectMapperSuccess("Facilities deleted successfully");
	}

	@Override
	public String deleteFacilitiesImage(UUID id) {
		// TODO Auto-generated method stub
		this.facilitiesImageRepository.deleteById(id);
		return utils.objectMapperSuccess("Facilities images successfully");
	}

}
