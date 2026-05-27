package com.artcode.booking.app.user;

import org.springframework.stereotype.Component;

import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.constant.TypeConstant;
import com.artcode.booking.app.security.PasswordUtil;





@Component
public class UserMapper {
	
	public UserResponse setUsersResponseToUser(UserResponse response, User user) {
		response.setId(user.getId());
		response.setMobileNo(user.getMobileNo());
		response.setEmail(user.getEmail());
		//response.setName(user.getName());
		//response.setName(user.getFirstName() != null || user.getLastName() != null ? user.getFirstName()+" "+user.getLastName():user.getName());
		String first = (user.getFirstName() != null) ? user.getFirstName() : "";
		String last = (user.getLastName() != null) ? user.getLastName() : "";
		String name = (user.getName() != null ? user.getName() : "");
		String combined = (first + " " + last).trim();

		response.setName(combined.isEmpty() ? user.getName() : combined);
		
		
		response.setFirstName(user.getFirstName() != null ? user.getFirstName() : name);
		response.setLastName(user.getLastName()!= null ? user.getLastName() : "");
		response.setActiveStatus(user.getActiveStatus());
		response.setType(user.getType());
		response.setProfilePic(user.getProfilePic());
	//	response.setUserName(user.getUserName());
	//	response.setRating(user.getRating());
		response.setRegistrationDate(user.getCreatedAt().toLocalDate());
		if(user.isDeleted()) {
			response.setDeletedStatus(StatusConstant.DELETED.value());
		}else {
			response.setDeletedStatus(StatusConstant.NOT_DELETED.value());
		}
	return response;
	}
	
	
	
	
	
	

	
	public User registerForUser(UserRequest usersRequest, User user) {
	//	user.setName(usersRequest.getName() ) ;
		user.setFirstName(usersRequest.getName() );
	//	user.setFirstName(usersRequest.getFirstName() );

		user.setLastName(usersRequest.getLastName());
		user.setEmail( usersRequest.getEmail());
		user.setPassword(PasswordUtil.getPasswordHash(usersRequest.getPassword()) );
		user.setActiveStatus(StatusConstant.ACTIVE.value());
		user.setMobileNo( usersRequest.getMobileNo() ); 
		user.setType(TypeConstant.USER.value());
		user.setFirebaseToken(usersRequest.getFirebaseToken());
		user.setAppOs(usersRequest.getAppOs());
		user.setAppVersion(usersRequest.getAppVersion());
		return user;
		
	}
	
	public User registerForUserV1(UserRequest usersRequest, User user) {
	//	user.setName(usersRequest.getName() ) ;
	//	user.setFirstName(usersRequest.getName() );
		user.setFirstName(usersRequest.getFirstName() );

		user.setLastName(usersRequest.getLastName());
		user.setEmail( usersRequest.getEmail());
		user.setPassword(PasswordUtil.getPasswordHash(usersRequest.getPassword()) );
		user.setActiveStatus(StatusConstant.ACTIVE.value());
		user.setMobileNo( usersRequest.getMobileNo() ); 
		user.setType(TypeConstant.USER.value());
		user.setFirebaseToken(usersRequest.getFirebaseToken());
		user.setAppOs(usersRequest.getAppOs());
		user.setAppVersion(usersRequest.getAppVersion());
		return user;
		
	}

}
