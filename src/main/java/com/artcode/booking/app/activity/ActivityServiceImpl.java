package com.artcode.booking.app.activity;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import com.artcode.booking.app.utils.JsonUtils;
import com.artcode.booking.app.utils.UploadFile;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {
	
	
	private final ActivityRepository  repository;
	private final JsonUtils utils;
	private final UploadFile uploadFile;
	
	
	
	@Override
	public String saveAndUpdate(ActivityRequest request, MultipartFile thumbnail) throws IOException {
	    Optional<Activity> optional = this.repository.findByActivityAndIsDeleted(request.getActivity(), false);

	    // Check if it's a duplicate only when adding a new activity or updating to a different existing one
	    if (optional.isPresent()) {
	        // if updating, allow if the ID matches the one found
	        if (request.getId() == null || !optional.get().getId().equals(request.getId())) {
	            return utils.objectMapperError("This activity already present");
	        }
	    }

	    Activity activity = null;
	    if (request.getId() != null) {
	        activity = this.repository.findById(request.getId()).orElse(new Activity());
	    } else {
	        activity = new Activity();
	    }

	    activity.setDescription(request.getDescription());
	    activity.setActivity(request.getActivity());

	    if (thumbnail != null) {
	        activity.setThumbnail(uploadFile.uploadFile(thumbnail, "activity-thumbnail"));
	    }

	    this.repository.save(activity);
	    return utils.objectMapperSuccess( request.getId() != null ? "Activity updated successfully" : "Activity save successfully");
	}


	@Override
	public String getById(UUID id) {
		
		Optional<Activity> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Activity activity = optional.get();
			ActivityResponse response = new ActivityResponse();
			response.setId(activity.getId());
			response.setActivity(activity.getActivity());
			response.setThumbnail(activity.getThumbnail());
			response.setDescription(activity.getDescription());
			return utils.objectMapperSuccess(response,"Activity save sucessfully");
		
		}
		
		
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String delete(UUID id) {
		// TODO Auto-generated method stub
		Optional<Activity> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Activity activity = optional.get();
			activity.setDeleted(true);
			this.repository.save(activity);
			return utils.objectMapperSuccess("Activity deleted sucessfully");
		}
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String getAll() {
		// TODO Auto-generated method stub
		List<Activity> activities = this.repository.findByIsDeletedOrderByCreatedAtDesc(false);
		List<ActivityResponse> activityResponses = activities.stream()
	            .sorted(Comparator.comparing(Activity::getActivity, String.CASE_INSENSITIVE_ORDER))
	            .map(activity->{
			ActivityResponse response = new ActivityResponse();
			response.setId(activity.getId());
			response.setActivity(activity.getActivity());
			response.setThumbnail(activity.getThumbnail());
			response.setDescription(activity.getDescription());
			return response;
			
		}).collect(Collectors.toList());
		
		return utils.objectMapperSuccess(activityResponses,"Activity deleted sucessfully");
	}

}
