package com.artcode.booking.app.user;

import java.io.IOException;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public interface UserService {
	
	String registerUser(UserRequest request , MultipartFile profilePic)   throws Exception;
	
	String registerUserV1(UserRequest request , MultipartFile profilePic)   throws Exception;
	
	String getAllUser(int pageNo, int pageSize, String sortBy, String sortOrder,String searchTerm, String status,String type);
	
	String getById (UUID id);
	
	String update (UUID id , UserRequest request, MultipartFile profilePic)throws IOException, Exception;
	
	String updatev1 (UUID id , UserRequest request, MultipartFile profilePic)throws IOException, Exception;
	
	String updateUserStatus (UUID id, String status);
	
	String updateRatingByUserId(UUID userId,String rating);
	
	String deleteAcount(UUID id);
	
	String saveSubAdmin(UserRequest request);
	
	String subAdminUserSave(SubAdminUserRequest request);
	
	String getAllUserList ();
	
	String deleteUser(UUID id);
	
	String deleteFirebaseToken(UUID id);

}
