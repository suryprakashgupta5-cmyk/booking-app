package com.artcode.booking.app.login;


import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.constant.TypeConstant;
import com.artcode.booking.app.refresh.token.RefreshToken;
import com.artcode.booking.app.refresh.token.RefreshTokenService;
import com.artcode.booking.app.security.JwtService;
import com.artcode.booking.app.security.PasswordUtil;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.user.UserMapper;
import com.artcode.booking.app.user.UserRepository;
import com.artcode.booking.app.user.UserResponse;
import com.artcode.booking.app.user.otp.UserOtp;
import com.artcode.booking.app.user.otp.UserOtpRepository;
import com.artcode.booking.app.utils.FunctionUtils;
import com.artcode.booking.app.utils.JavaMail;
import com.artcode.booking.app.utils.JsonUtils;

import jakarta.persistence.criteria.Predicate;

@Service
public class LoginServiceImpl implements LoginService {

	
	private final UserRepository userRepository;
	private final UserOtpRepository userOtpRepository;
	private final JsonUtils utils;
	private final UserMapper mapper;
	private final UserOtpRepository otpRepository;
	private final JavaMail javaMail;
	private final RefreshTokenService refreshTokenService;
	private final JwtService jwtService;
	
	
	public LoginServiceImpl(UserRepository userRepository, UserOtpRepository userOtpRepository, JsonUtils utils,
			UserMapper mapper, UserOtpRepository otpRepository, JavaMail javaMail,
			RefreshTokenService refreshTokenService, JwtService jwtService) {
		super();
		this.userRepository = userRepository;
		this.userOtpRepository = userOtpRepository;
		this.utils = utils;
		this.mapper = mapper;
		this.otpRepository = otpRepository;
		this.javaMail = javaMail;
		this.refreshTokenService = refreshTokenService;
		this.jwtService = jwtService;
		
	}

	
	final String secretKey = "Y2q1eQQ0zhGUmzN8mKL0D";

	@Value("${security.jwt.token.expiration-time}")
	private long validityInMilliseconds;

	private static final Logger log = LoggerFactory.getLogger(LoginServiceImpl.class);

	@Override
	public String loginForMobile(LoginRequest request) throws Exception {
		// Validate input fields
		if (request.getEmail().isBlank() || request.getPassword().isBlank()) {
			return utils.objectMapperError(request.getEmail().isBlank() ? "Email is required" : "Password is required");
		}

		try {

			User users = this.userRepository.getByEmailAndTypeAndIsDeleted(request.getEmail(),TypeConstant.USER.value(), false);
			if (users == null) {
				return utils.objectMapperError("User not found");
			}

			if (users.getActiveStatus().equals(StatusConstant.INACTIVE.value())) {
				return utils.objectMapperError("User is currently In-Active.please contact to admin");
			}
			// Authenticate the user
			User userDetails = authenticateUser2(request.getEmail(), request.getPassword(), users.getType());

			if (userDetails.getActiveStatus().equals("DE_ACTIVE")) {
				return utils.objectMapperError("User is De-Active");
			}
			// Generate JWT token and map the response
			String token = jwtService.generateToken(userDetails);
			RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getEmail(),
					userDetails.getType());

			UserResponse response = new UserResponse();
			response.setToken(token);
			response.setRefreshToken(refreshToken.getToken());
			mapper.setUsersResponseToUser(response, userDetails);

			userDetails.setFirebaseToken(request.getFirebaseToken());
			userDetails.setAppOs(request.getAppOs());
			userDetails.setAppVersion(request.getAppVersion());
			// Save user state if necessary (consider removing if no updates are made)
			userRepository.save(userDetails);

			// Return success response
			return utils.objectMapperSuccess(response, "Logged in successfully");
		} catch (AuthenticationException ae) {
			log.error("Authentication failed for user: {}", request.getEmail());
			return utils.objectMapperError("Credentials entered are invalid. Please check your email or password.");
		} catch (Exception e) {
			log.error("An error occurred during login: {}", e.getMessage());
			return utils.objectMapperError("Credentials entered are invalid.");
		}
	}

	public String login(LoginRequest request) throws Exception {

		try {
			User users = this.userRepository.findByEmailAndIsDeleted(request.getEmail(), false);
			if (users == null) {
				return utils.objectMapperError("User not found");
			}

			UserResponse response = new UserResponse();
			mapper.setUsersResponseToUser(response, users);

			User userDetails = authenticateUser2(request.getEmail(), request.getPassword(), users.getType()); // Pass
																													// the
																				
			
			
			// role
			String token = jwtService.generateToken(userDetails);
			response.setToken(token);
			RefreshToken refreshToken = refreshTokenService.createRefreshToken(users.getEmail(), users.getType());
			response.setRefreshToken(refreshToken.getToken());

			users = this.userRepository.save(users);

			return utils.objectMapperSuccess(response, "logged in successfully");

		}

		catch (AuthenticationException ae) {
			log.error("Authentication failed");
			return utils.objectMapperError(
					"Credentials entered are invalid, please check the combination of entered / Email ID or Password.");
		}
	}

	public User authenticateUser2(String username, String password, String role) throws Exception {
		// Fetch user by email or username
		Optional<User> optionalUser = username.contains("@")
				? userRepository.findByEmailAndTypeAndIsDeleted(username, role, false)
				: Optional.ofNullable(userRepository.findByEmailAndIsDeleted(username, false));

		// Validate user existence
		User user = optionalUser.orElseThrow(() -> new Exception("Invalid credentials or user does not exist"));

		// Validate role and password
		if (!user.getType().equals(role) || !PasswordUtil.matchPassword(password, user.getPassword())) {
			throw new Exception("Invalid credentials or role mismatch");
			
		}

		Map<String, Object> map = new HashMap<>();
		map.put("user", user);

		return user;
	}

	@Override
	public String setNewPassword(String email, String password ,String type) {
		
		Optional<User>	 users = userRepository.findByEmailAndTypeAndIsDeleted(email, TypeConstant.ADMIN.value(), false);

		if (users.isEmpty()) {
		    users = userRepository.findByEmailAndTypeAndIsDeleted(email, TypeConstant.SUBADMIN.value(), false);
		}

		if (users.isEmpty()) {
		    users = userRepository.findByEmailAndTypeAndIsDeleted(email, TypeConstant.USER.value(), false);
		}

		if (users.isEmpty()) {
		    return utils.objectMapperError("This email is not registered");
		}

		if (users != null) {
			users.get().setPassword(PasswordUtil.getPasswordHash(password));
			this.userRepository.save(users.get());

			log.info("password updated for user : {}", email);
			return utils.objectMapperSuccess("Password changed successfully");
		}

		log.info("incorrect email : {}", email);
		return utils.objectMapperError("your password is incorrect");
	}

//
	@Override
	public String changePassword(ChangePasswordRequest passwordRequest) {

		if (passwordRequest.getNewPassword().equals(passwordRequest.getOldPassword())) {
			return utils.objectMapperError("New password cannot be old password");
		}

		User user = this.userRepository.getByIdAndIsDeleted(passwordRequest.getId(), false);
		if (PasswordUtil.matchPassword(passwordRequest.getOldPassword(), user.getPassword())) {
			user.setPassword(PasswordUtil.getPasswordHash(passwordRequest.getNewPassword()));
			this.userRepository.save(user);

			return utils.objectMapperSuccess("Password changed successfully");

		}
		return utils.objectMapperError("Enter correct old password");
	}

	@Override
	public String forgetPassword(String email, String type) throws Exception {

		if (email == null || email.isEmpty()) {
			return utils.objectMapperError("Email cannot be null or empty");
		}

	Optional<User>	 users = userRepository.findByEmailAndTypeAndIsDeleted(email, TypeConstant.ADMIN.value(), false);

		if (users.isEmpty()) {
		    users = userRepository.findByEmailAndTypeAndIsDeleted(email, TypeConstant.SUBADMIN.value(), false);
		}

		if (users.isEmpty()) {
		    users = userRepository.findByEmailAndTypeAndIsDeleted(email, TypeConstant.USER.value(), false);
		}

		if (users.isEmpty()) {
		    return utils.objectMapperError("This email is not registered");
		}

		UserOtp userOtp = userOtpRepository.findByEmail(email);
		if (userOtp == null) {
			userOtp = new UserOtp();
		}

		userOtp.setEmail(email);
		 userOtp.setOtp(FunctionUtils.generateOtp(6));
		//userOtp.setOtp("111111");

		userOtpRepository.save(userOtp);
		final UserOtp finalUserOtp = userOtp;
		
		String name =users.get().getFirstName() != null ? users.get().getFirstName()+" "+users.get().getLastName(): null;

		Thread mailThread = new Thread(new Runnable() {
		    @Override
		    public void run() {
		        try {
		            javaMail.sendMail("Verification OTP", email, FunctionUtils.emailMsg(finalUserOtp.getOtp(),name), null);
		        } catch (Exception e) {
		            e.printStackTrace();
		        }
		    }
		});
		mailThread.start();
		return utils.objectMapperSuccess("OTP sent successfully");
	}

	@Override
	public String forgetAdminPassword(String email) {
		Optional<User> optional = this.userRepository.getByIsDeletedAndEmail(false, email);
		if (optional.isPresent()) {
			UserOtp usersOtp = userOtpRepository.findByEmail(email);
			if (usersOtp == null) {
				usersOtp = new UserOtp();
			}
			usersOtp.setEmail(email);

			 usersOtp.setOtp(FunctionUtils.generateOtp(4));
		//	usersOtp.setOtp("1111");
			userOtpRepository.save(usersOtp);
			String name = optional.get().getFirstName()+" "+optional.get().getLastName();
//					JavaMailUtil.sendMail("Verification otp", email, FunctionUtils.emailMsg(usersOtp.getOtp()), null);
			try {
				javaMail.sendMail("Verification otp", email, FunctionUtils.emailMsg(usersOtp.getOtp(),name), null);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return utils.objectMapperSuccess("Successfully saved");
		}
		return utils.objectMapperError("email is not valid");

	}

	@Override
	public String verifyOtp(String email, String otp) {
		UserOtp usersOtp = otpRepository.findByEmail(email);
		if (usersOtp == null) {
			return utils.objectMapperError("Invalid otp");
		}

		if (usersOtp.getOtp().equals(otp)) {
			otpRepository.delete(usersOtp);
			return utils.objectMapperSuccess("Otp verified");
		}else {
			
			return utils.objectMapperError("OTP is invalid");
		}
		

	}

	@Override
	public String verifyPassword(String password, UUID id) {
		// TODO Auto-generated method stub
		User user = this.userRepository.getByIdAndIsDeleted(id, false);
		if (PasswordUtil.matchPassword(password, user.getPassword())) {

			return utils.objectMapperSuccess("your password is match");

		} else {
			return utils.objectMapperError("Confirm password do not match new password");
		}

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String guestLogin() throws Exception {

		String guestToken = UUID.randomUUID().toString();


		User user = new User();
	//	user.setName("guest");
		user.setFirstName("guest");
		user.setGuestToken(guestToken);
		user.setEmail(guestToken+"@gmail.com");
		user.setPassword(PasswordUtil.getPasswordHash(secretKey));
		user.setType("guest"); // Assign multiple roles
		user.setExpiryDate(Instant.now().plusMillis(validityInMilliseconds));
		user = userRepository.save(user);

		

	

		User userDetails = authenticateUser2(user.getEmail(), secretKey, user.getType());

		// Generate JWT token and map the response
		String token = jwtService.generateToken(userDetails);

		// Prepare response
		AuthenticationResponse response = new AuthenticationResponse();
		response.setId(user.getId());
		response.setGuestToken(user.getGuestToken());
		response.setName(user.getFirstName());
		// response.setType(user.getType());
		response.setAccessToken(token);
		System.out.println("api implemented");
		return utils.objectMapperSuccess(response, "Guest login successfully!!");
	}
	
	@Scheduled(cron = "0 0 0 * * ?") //// Corn expression for midnight every day
	@Transactional
	public String cronForGuestLoginExpiry() {
		Specification<User> userExpiredSpecification = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			LocalDateTime now = LocalDateTime.now();
			Predicate expiryPredicate = criteriaBuilder.lessThanOrEqualTo(root.get("expiryDate"), now);
			predicates.add(expiryPredicate);

			query.orderBy(criteriaBuilder.desc(root.get("id")));
			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};



		List<User> usersToDelete = userRepository.findAll(userExpiredSpecification);

		usersToDelete = usersToDelete.stream()
				.filter(user -> user.getType().contains("guest") && !user.isDeleted()).toList();
		userRepository.deleteAll(usersToDelete);
		return utils.objectMapperSuccess("Guest login expired");
	}


	
	
	
}