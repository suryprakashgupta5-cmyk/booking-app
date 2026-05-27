package com.artcode.booking.app.swimming.description;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;


import com.artcode.booking.app.utils.JsonUtils;

@Service
public class SwimmingDescriptionServiceImpl implements SwimmingDescriptionService{
	
	
	private final SwimmingDescriptionRepository repository;
	private final JsonUtils utils;
	
	public SwimmingDescriptionServiceImpl(SwimmingDescriptionRepository repository, JsonUtils utils) {
		super();
		this.repository = repository;
		this.utils = utils;
	}



	@Override
	public String saveAndUpdate(SwimmingDescriptionDto request) {
		// TODO Auto-generated method stub
		SwimmingDescription swimmingDescription = null;
		if(request.getId() != null) {
			swimmingDescription = this.repository.findById(request.getId()).orElse(new SwimmingDescription());
			
		}else {
			swimmingDescription = new SwimmingDescription();
		}
		
		swimmingDescription.setDescription(request.getDescription());
		this.repository.save(swimmingDescription);
		return utils.objectMapperSuccess( request.getId() != null ? "Swimming description updated successfully" : "Swimming description saved successfully");
		
		
	}

	@Override
	public String getById(UUID id) {
		Optional<SwimmingDescription> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			SwimmingDescription swimmingDescription = optional.get();
			SwimmingDescriptionDto response = new SwimmingDescriptionDto();
			response.setId(swimmingDescription.getId());
			response.setDescription(swimmingDescription.getDescription());
			return utils.objectMapperSuccess(response,"Swimming description get successfully");
		}
		return utils.objectMapperError("record not found");
	}

	@Override
	public String getAll() {
		List<SwimmingDescription> conditions = this.repository.findAll();
		List<SwimmingDescriptionDto> conditionDtos = conditions.stream().map(termsAndCondition->{
			SwimmingDescriptionDto response = new SwimmingDescriptionDto();
			response.setId(termsAndCondition.getId());
			response.setDescription(termsAndCondition.getDescription());
			return response;
		}).collect(Collectors.toList());
		
		return utils.objectMapperSuccess(conditionDtos,"Swimming description get successfully");
	}

}
