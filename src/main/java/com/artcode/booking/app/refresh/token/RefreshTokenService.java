package com.artcode.booking.app.refresh.token;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.artcode.booking.app.exception.CustomException;
import com.artcode.booking.app.security.JwtService;
import com.artcode.booking.app.security.PasswordUtil;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.user.UserRepository;
import com.artcode.booking.app.utils.JsonUtils;

import lombok.RequiredArgsConstructor;






@Service
@RequiredArgsConstructor
public class RefreshTokenService {
	
	
	private final JwtService jwtService;
	private final JsonUtils utils;
	private final RefreshTokenRepository refreshTokenRepository;
	private final UserRepository userRepository;
	
	
	
	
	
	

	private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);


	private long refreshTokenDurationMs = Duration.ofDays(45).toMillis();


	//private long refreshTokenDurationMs = 1728000000; // 20 day
	
//	private long refreshTokenDurationMs = 216000000; // 2.5 day
	
	//private long refreshTokenDurationMs = 240000;// 3 minute 300,000
	
	//private long refreshTokenDurationMs = 300000;// 5 minute 300,000
	
//	private long refreshTokenDurationMs = 300000;

	
	
	
	public Optional<RefreshToken> findByToken(String token) {
		return refreshTokenRepository.findByToken(token);
	}

	
	
	public RefreshToken createRefreshToken(String Email , String type) {
		RefreshToken refreshToken = new RefreshToken();

		User usergetfrommobile = userRepository.getByEmailAndTypeAndIsDeleted(Email,type, false);
		if(usergetfrommobile != null) {
			List<RefreshToken> refreshTokens= this.refreshTokenRepository.findByUserId(usergetfrommobile.getId());
			refreshTokenRepository.deleteAll(refreshTokens);
		}
		refreshToken.setUser(usergetfrommobile);

		refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
		refreshToken.setToken(UUID.randomUUID().toString());

		refreshToken = refreshTokenRepository.save(refreshToken);
		return refreshToken;
	}

	public RefreshToken verifyExpiration(RefreshToken token) {
		if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
			refreshTokenRepository.delete(token);
			throw new CustomException("Refresh token was expired. Please make a new signin request", HttpStatus.FORBIDDEN);//403
		}
		return token;
	}
	

	
	
	public String refreshtoken( RefreshTokenRequest request) {
	    try {
	        String requestRefreshToken = request.getRefreshToken();
	        Optional<RefreshToken> refreshToken = findByToken(requestRefreshToken);
	        RefreshToken verifiedToken =verifyExpiration(refreshToken.get());
	        User user = verifiedToken.getUser();
	        //User userDetails = authenticateUser2(user.getEmail(), user.getPassword(), user.getType());

	        
	        String token = jwtService.generateTokenFromUsername(user);
	       // String token = jwtService.generateToken(userDetails);
	        RefreshTokenResponse refreshTokenResponse = new RefreshTokenResponse();
	        refreshTokenResponse.setAccessToken(requestRefreshToken);
	        refreshTokenResponse.setRefreshToken(token);
	        
	        this.refreshTokenRepository.delete(refreshToken.get());
	       
	        
	        log.info(" Access Token : {} Refresh Token key : {}", token, requestRefreshToken);
	   //     return ResponseEntity.ok(new RefreshTokenResponse(token, requestRefreshToken));
	        return utils.objectMapperSuccess(refreshTokenResponse, "get refresh token");
	    }  catch (CustomException e) {
	    	log.error("Refresh token has expired");
	    	//throw new CustomException("Refresh token has expired", HttpStatus.FORBIDDEN);//403
	    	 return utils.objectMapperError( "Refresh token has expired");
	    } catch (Exception ex) {
	    	log.error("Refresh token was invalid");
	    	//throw new CustomException("Refresh token was invalid. Please make a new signin request", HttpStatus.UNAUTHORIZED);//401
	    	return utils.objectMapperError( "Refresh token was invalid. Please make a new signin request");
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
	      //  return utils.objectMapperError("Invalid credentials or role mismatch");
	    }
	    
	   
	    Map<String,Object> map = new HashMap<>();
	    map.put("user", user);

	    return user;
	}
	

}
