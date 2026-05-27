package com.artcode.booking.app.location;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.artcode.booking.app.utils.JsonUtils;

import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService{
	
	
	private final LocationRepository repository;
	private final JsonUtils utils;
	
	
	

	@Override
	public String saveAndUpdate(LocationDto request) {
		Location location;
		if(request.getId() != null) {
			location = this.repository.findById(request.getId()).orElse(new Location());
			
		}else {
			location = new Location();
		}
		
		location.setLocation(request.getLocation());
		 repository.save(location);
		    return utils.objectMapperSuccess(request.getId() != null ? "Location updated successfully" : "Location saved successfully");
	}

	@Override
	public String delete(UUID id) {
		// TODO Auto-generated method stub
		Optional<Location> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Location location = optional.get();
			location.setDeleted(true);
			this.repository.save(location);
			return utils.objectMapperSuccess("Location delete successfully");
		}
		
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String getAll() {
		// TODO Auto-generated method stub
		List<Location> locations = this.repository.findByIsDeletedOrderByCreatedAtDesc(false);
		List<LocationDto> dtos = locations.stream().map(r-> {
			LocationDto response = new LocationDto();
			response.setId(r.getId());
			response.setLocation(r.getLocation());
			return response;
		}).collect(Collectors.toList());
			
	return utils.objectMapperSuccess(dtos, "Get all location");
	}

	@Override
	public String getById(UUID id) {
		// TODO Auto-generated method stub
		Optional<Location> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Location location = optional.get();
			LocationDto response = new LocationDto();
			response.setId(location.getId());
			response.setLocation(location.getLocation());
			return utils.objectMapperSuccess(response,"Location get successfully");
		}
		return utils.objectMapperError("Record not found");
	}

}
