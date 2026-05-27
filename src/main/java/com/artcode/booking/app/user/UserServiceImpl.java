package com.artcode.booking.app.user;


import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.constant.TypeConstant;
import com.artcode.booking.app.logo.image.Logo;
import com.artcode.booking.app.logo.image.LogoRepository;
import com.artcode.booking.app.security.JwtService;
import com.artcode.booking.app.security.PasswordUtil;
import com.artcode.booking.app.utils.FunctionUtils;
import com.artcode.booking.app.utils.JavaMail;
import com.artcode.booking.app.utils.JsonUtils;
import com.artcode.booking.app.utils.UploadFile;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	
	
	 private  final UserMapper mapper;
	 private final UserRepository repository;
	 private final JsonUtils utils;
	 private final UploadFile uploadFile;
	 private final JwtService jwtService;
	 private final JavaMail javaMail;
	 private final LogoRepository logoRepository;
	
	 @Override
	@Transactional
	public String registerUser(UserRequest request, MultipartFile profilePic) throws Exception {


		User userCheck = this.repository.findByEmailAndIsDeleted(request.getEmail(), false);
		if(userCheck != null) {
			return utils.objectMapperError("User already present");
		}
		
		User user  = new User();

	    // Map user data from the request
	    mapper.registerForUser(request, user);

	    // Handle profile picture upload if provided
	    if (profilePic != null && user.getId() == null) {  // Only upload for new users
	        user.setProfilePic(uploadFile.uploadFile(profilePic, "profilePic"));
	    }

	    // Save user if it's a new user
	    if (user.getId() == null) {
	        repository.save(user);
	    }

	    // Generate token for the user
	    String token = jwtService.generateToken(
	            authenticateUser2(request.getEmail(), request.getPassword(), user.getType())
	    );

	    
	    // Prepare and return response
	    Map<String, Object> response = Map.of(
	            "id", user.getId(),
	            "token", !token.isBlank() ? token : "",
	            "user", user
	    );

	    return utils.objectMapperSuccess(response, "User Registered Successfully");
	}
	 
	 
	 
	 @Override
		public String registerUserV1(UserRequest request, MultipartFile profilePic) throws Exception {
			User userCheck = this.repository.findByEmailAndIsDeleted(request.getEmail(), false);
			if(userCheck != null) {
				return utils.objectMapperError("User already present");
			}
			
			User user  = new User();

		    // Map user data from the request
		    mapper.registerForUserV1(request, user);

		    // Handle profile picture upload if provided
		    if (profilePic != null && user.getId() == null) {  // Only upload for new users
		        user.setProfilePic(uploadFile.uploadFile(profilePic, "profilePic"));
		    }

		    // Save user if it's a new user
		    if (user.getId() == null) {
		        repository.save(user);
		    }

		    // Generate token for the user
		    String token = jwtService.generateToken(
		            authenticateUser2(request.getEmail(), request.getPassword(), user.getType())
		    );

		    
		    // Prepare and return response
		    Map<String, Object> response = Map.of(
		            "id", user.getId(),
		            "token", !token.isBlank() ? token : "",
		            "user", user
		    );

		    return utils.objectMapperSuccess(response, "User Registered Successfully");
		}

	
	public User authenticateUser2(String username, String password, String role) throws Exception {
	    // Fetch user by email or username
		 Optional<User> optionalUser = username.contains("@")
		            ? repository.findByEmailAndTypeAndIsDeleted(username, role, false) 
		            : Optional.ofNullable(repository.findByEmailAndIsDeleted(username, false));

	    // Validate user existence
	    User user = optionalUser.orElseThrow(() -> new Exception("Invalid credentials or user does not exist"));

	    // Validate role and password
	    if (!user.getType().equals(role) || !PasswordUtil.matchPassword(password, user.getPassword())) {
	        throw new Exception("Invalid credentials or role mismatch");
	      //  return utils.objectMapperError("Invalid credentials or role mismatch");
	    }
	    
	   
	    Map<String,Object> map = new HashMap<>();
	    map.put("user", user);

	    return user;
	}


	@Override
	public String getAllUser(int pageNo, int pageSize, String sortBy, String sortOrder,String searchTerm, String status,String type) {
		// TODO Auto-generated method stub
		Specification<User>specification = searchSpecification(searchTerm,status,type);
		Pageable pageable = PageRequest.of(pageNo, pageSize, Direction.fromString(sortOrder), sortBy);
		Page<User> page = this.repository.findAll(specification, pageable);
		List<UserResponse> userResponses = new ArrayList<>();
		List<UserResponse> responses = page.getContent()
				.stream()
				.filter(user -> user.getType().equals(type))
				.map(user ->{
					UserResponse response = new UserResponse();
					mapper.setUsersResponseToUser(response, user);
					return response;
				}).collect(Collectors.toList());
		

		PageImpl<UserResponse> impl = new PageImpl<>(responses, pageable, page.getTotalElements());
		return utils.objectMapperSuccess(impl, "Get All User List Successfully");
		
	}
	

	
	
	
	
	
	private Specification<User> searchSpecification(String searchTerm , String status,String type) {
		
		return (Root<User> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> { 

			List<Predicate> predicates = new ArrayList<>();		
			
	
			 if (!StringUtils.isBlank(searchTerm)) {
		            String searchPattern = "%" + searchTerm + "%";
		          
		            Predicate[] searchPredicates = {
	    		
		           		 criteriaBuilder.like(root.get("name"), searchPattern)	,            		
		            		 criteriaBuilder.like(root.get("mobileNo"), searchPattern),
		            		 criteriaBuilder.like(root.get("email"), searchPattern),
	            		
		            		 };

		            
		            predicates.add(criteriaBuilder.or(searchPredicates));
		        }
			 

			 
			 if (!StringUtils.isBlank(status)) {
				 if(status.equals(StatusConstant.ACTIVE.value())) {
					 Predicate active = criteriaBuilder.equal(root.get("activeStatus"), StatusConstant.ACTIVE.value()); 
					 predicates.add(active);
				 }else if(status.equals(StatusConstant.INACTIVE.value())) {
					 Predicate inactive = criteriaBuilder.equal(root.get("activeStatus"), StatusConstant.INACTIVE.value()); 
					 predicates.add(inactive);
				 }else if(status.equals(StatusConstant.DELETED.value())) {
					 Predicate delete =  criteriaBuilder.equal(root.get("isDeleted"), true);
					 predicates.add(delete);
				 }else if(status.equals(StatusConstant.NOT_DELETED.value())) {
					 Predicate notDelete =  criteriaBuilder.equal(root.get("isDeleted"), false);
					 predicates.add(notDelete);
				 }
				 
			 }
			 
			 if(type != null) {
				 Predicate userType =  criteriaBuilder.equal(root.get("type"), type);
				 predicates.add(userType);
			 }
			 

			  predicates.add(criteriaBuilder.equal(root.get("isDeleted"),false));
			
		        
			query.where(criteriaBuilder.and(predicates.toArray(new Predicate[0])))
		       	 .orderBy(criteriaBuilder.desc(root.get("createdAt")));
	    
			return query.getRestriction();
		};
	}

	@Override
	public String getById(UUID id) {
		// TODO Auto-generated method stub
		
		Optional<User> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			User user = optional.get();
			UserResponse response = new UserResponse();
			mapper.setUsersResponseToUser(response, user);
			return utils.objectMapperSuccess(response,"User Response Get Sucessfully");
		}
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String update(UUID id , UserRequest request , MultipartFile profilePic) throws Exception {
		
		Optional<User> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			User user = optional.get();
			
			if(!user.getEmail().equals(request.getEmail())) {
				Optional<User> emailCheck = this.repository.getByEmailAndIsDeleted(request.getEmail(), false);
				if(emailCheck.isPresent() ) {
					return utils.objectMapperError("This email already present.Please use another email.");
				}
			}
			
			
			user.setFirstName(request.getName());
			//user.setFirstName(request.getFirstName());
			//user.setLastName(request.getLastName());
			user.setEmail(request.getEmail() );
			user.setPassword(request.getPassword() != null ?PasswordUtil.getPasswordHash(request.getPassword()) : user.getPassword());
			user.setActiveStatus(StatusConstant.ACTIVE.value());
			user.setMobileNo(request.getMobileNo() );
		//	user.setUserName(request.getUserName() != null ? request.getUserName() : user.getUserName());
			
			if(profilePic != null) {
				user.setProfilePic(uploadFile.uploadFile(profilePic, "profilePic"));
			}
			
			this.repository.save(user);
			
			 String token = jwtService.generateToken(authenticateUser3(user.getEmail(), user.getType()));
			 Map<String, Object> map = new HashMap<>();
			 map.put("token", token);
			
			 String msg = null;
			 
			 if(user.getType().equals(TypeConstant.USER.value())) {
				 msg = "User updated Sucessfully";
			 }else if(user.getType().equals(TypeConstant.SUBADMIN.value())) {
				 msg = "SubAdmin updated Sucessfully";
			 }else if(user.getType().equals(TypeConstant.ADMIN.value())) {
				 msg = "Admin updated Sucessfully";
			 }
			 
			 
			return utils.objectMapperSuccess(map,msg);
		}
		return utils.objectMapperError("Record not found");
	}
	
	@Override
	public String updatev1(UUID id, UserRequest request, MultipartFile profilePic) throws IOException, Exception {
		Optional<User> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			User user = optional.get();
			
			if(!user.getEmail().equals(request.getEmail())) {
				Optional<User> emailCheck = this.repository.getByEmailAndIsDeleted(request.getEmail(), false);
				if(emailCheck.isPresent() ) {
					return utils.objectMapperError("This email already present.Please use another email.");
				}
			}
			
			
		//	user.setName(request.getName() );
			user.setFirstName(request.getFirstName());
			user.setLastName(request.getLastName());
			user.setEmail(request.getEmail() );
			user.setPassword(request.getPassword() != null ?PasswordUtil.getPasswordHash(request.getPassword()) : user.getPassword());
			user.setActiveStatus(StatusConstant.ACTIVE.value());
			user.setMobileNo(request.getMobileNo() );
		//	user.setUserName(request.getUserName() != null ? request.getUserName() : user.getUserName());
			
			if(profilePic != null) {
				user.setProfilePic(uploadFile.uploadFile(profilePic, "profilePic"));
			}
			
			this.repository.save(user);
			
			 String token = jwtService.generateToken(authenticateUser3(user.getEmail(), user.getType()));
			 Map<String, Object> map = new HashMap<>();
			 map.put("token", token);
			
			 String msg = null;
			 
			 if(user.getType().equals(TypeConstant.USER.value())) {
				 msg = "User updated Sucessfully";
			 }else if(user.getType().equals(TypeConstant.SUBADMIN.value())) {
				 msg = "SubAdmin updated Sucessfully";
			 }else if(user.getType().equals(TypeConstant.ADMIN.value())) {
				 msg = "Admin updated Sucessfully";
			 }
			 
			 
			return utils.objectMapperSuccess(map,msg);
		}
		return utils.objectMapperError("Record not found");
	}
	
	public User authenticateUser3(String username, String role) throws Exception {
	    // Fetch user by email or username
		 Optional<User> optionalUser = username.contains("@")
		            ? repository.findByEmailAndTypeAndIsDeleted(username, role, false) 
		            : Optional.ofNullable(repository.findByEmailAndIsDeleted(username, false));

	    // Validate user existence
	    User user = optionalUser.orElseThrow(() -> new Exception("Invalid credentials or user does not exist"));

	    // Validate role and password
	    if (!user.getType().equals(role)) {
	        throw new Exception("Invalid credentials or role mismatch");
	    }
	    
	   
	    Map<String,Object> map = new HashMap<>();
	    map.put("user", user);

	    return user;
	}

	@Override
	public String updateUserStatus(UUID id, String status) {
		Optional<User> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			User user = optional.get();
			user.setActiveStatus(status);
			this.repository.save(user);
			return utils.objectMapperSuccess("User Status Updated Sucessfully");
		}
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String updateRatingByUserId(UUID userId, String rating) {
		Optional<User> optional = this.repository.findById(userId);
		if(optional.isPresent()) {
			User user = optional.get();
			this.repository.save(user);
			return utils.objectMapperSuccess("User rating Updated Sucessfully");
		}
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String deleteAcount(UUID id) {
		// TODO Auto-generated method stub
		Optional<User> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			User user = optional.get();
			user.setDeleted(true);
			this.repository.save(user);
			
			String msg = user.getType().equals(TypeConstant.USER.value()) ? "Account deleted successfully" : "Sub admin deleted successfully ";
			return utils.objectMapperSuccess(msg);
		}
		return utils.objectMapperError("Record not found");
	}


	@Override
	public String saveSubAdmin(UserRequest request) {
		// TODO Auto-generated method stub
		
		User user1 = this.repository.findByEmailAndIsDeleted(request.getEmail(), false);
		if(user1 != null) {
			return utils.objectMapperError("User already present");
		}
		User user = new User();
//		user.setName(request.getName() != null ? request.getName() :user.getName());
//		if(request.getFirstName() != null && request.getLastName() != null ) {
			user.setFirstName(request.getFirstName() != null ? request.getFirstName() : user.getFirstName());
			user.setLastName(request.getLastName() != null ? request.getLastName() : user.getLastName());
		
		
		user.setEmail( request.getEmail () != null ?  request.getEmail() : user.getEmail());
		user.setPassword(request.getPassword() != null ?PasswordUtil.getPasswordHash(request.getPassword()) : user.getPassword());
		user.setActiveStatus(StatusConstant.ACTIVE.value());
		user.setMobileNo(request.getMobileNo() !=  null? request.getMobileNo() : user.getMobileNo());
		user.setType(TypeConstant.SUBADMIN.value());
		this.repository.save(user);
		
		Thread mailThread = new Thread(new Runnable() {
		    @Override
		    public void run() {
		        try {
		            javaMail.sendLogoMail("Schloss Warnsdorf Privatklinik login", request.getEmail(), FunctionUtils.invitationMsg(request.getPassword(), request.getEmail()), null);

		        } catch (Exception e) {
		            e.printStackTrace();
		        }
		    }
		});
		mailThread.start();
		
		
		
		return utils.objectMapperSuccess("Sub-Admin save successfully");
	}


	@Override
	public String subAdminUserSave(SubAdminUserRequest request) {
		// TODO Auto-generated method stub
		User user = new User();
		//user.setName(request.getName() != null ? request.getName() :user.getName());
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setEmail( request.getEmail () != null ?  request.getEmail() : user.getEmail());
		user.setActiveStatus(StatusConstant.ACTIVE.value());
		user.setType(TypeConstant.USER.value());
		this.repository.save(user);
		Map<String, Object> map = new HashMap<>();
		map.put("userId", user.getId());
		return utils.objectMapperSuccess(map,"User save successfully");
	}


	@Override
	public String getAllUserList() {
		// TODO Auto-generated method stub
		List<User> users = this.repository.findByActiveStatusAndTypeAndIsDeleted(StatusConstant.ACTIVE.value(),TypeConstant.USER.value(),false);
		List<UserListResponse> userListResponses = users.stream().map(user ->{
			UserListResponse response = new UserListResponse();
			response.setId(user.getId());
			response.setName(user.getFirstName() + " "+ user.getLastName());
			return response;
		}).collect(Collectors.toList());
		
		return utils.objectMapperSuccess(userListResponses, "Get all user list");
	}


	@Override
	public String deleteUser(UUID id) {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public String deleteFirebaseToken(UUID id) {
		// TODO Auto-generated method stub
		Optional<User> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			User user = optional.get();
			user.setFirebaseToken(null);
			this.repository.save(user);
			return utils.objectMapperSuccess("Firebase token deleted successfully");
			
		}
		return utils.objectMapperError("Record not found");
	}



	


	
	
	
	 
	

	
	
}
