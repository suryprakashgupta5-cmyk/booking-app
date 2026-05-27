package com.artcode.booking.app.security;

import java.security.Key;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.artcode.booking.app.exception.CustomException;
import com.artcode.booking.app.user.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtService {

    @Value("${security.jwt.token.secret-key}")
    private String secretKey;

//    @Value("${security.jwt.token.expire-length:172800000}") // Default 48 hours
//    private long validityInMilliseconds;
//    
//    @Value("${security.jwt.token.expire-length:12960000000}") // Default 15 days
//    private long validityInMilliseconds;
    
    @Value("${security.jwt.token.expire-length:2592000000}") // Default 30 days
    private long validityInMilliseconds;
    
	

    
//    @Value("${security.jwt.token.expire-length:120000}") // Default 1 min
//    private long validityInMilliseconds;
    
//   @Value("${security.jwt.token.expire-length:180000}") // Default 3 min
//   private long validityInMilliseconds;

    // Generate JWT token
//    public String generateToken(Authentication authentication, String role) {
//         UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//
//        // Create claims
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("roles", role);
//
//        return createToken(claims, userDetails.getUsername());
//    }
    
    public String generateToken(User user) {
     //   UserDetails userDetails = (UserDetails) authentication.getPrincipal();

       // Create claims
        Map<String, Object> claims = new HashMap<>();
       claims.put("roles", user.getType());

       return createToken(claims, user.getEmail());
   }

    // Create JWT token with claims and username
    private String createToken(Map<String, Object> claims, String username) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);
        
       

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(SignatureAlgorithm.HS256, getSignKey())
                .compact();
    } 
    
    

    
//    public String generateTokenFromUsername(String username) {
//    	  Date now = new Date();
//    	  //180000//216000000
//          Date validity = new Date(now.getTime() + 180000);
//		return Jwts.builder().setSubject(String.valueOf(username))
//				.setIssuedAt(new Date(System.currentTimeMillis()))
//				.setExpiration(validity)//3 minute
//				.signWith(getSignKey(),SignatureAlgorithm.HS256 )
//				.compact();
//				
//}
    
    public String generateTokenFromUsername(User user) {
    	 Map<String, Object> claims = new HashMap<>();
         claims.put("roles", user.getType());

         return generateTokenFromUsernameFromClaim(claims, user.getEmail());
				
	
    }			
		
    public String generateTokenFromUsernameFromClaim(Map<String, Object> claims,String username) {	
    	  Date now = new Date();
      	  //180000//216000000
            Date validity = new Date(now.getTime() + 216000000);
            
//    		return Jwts.builder().setSubject(String.valueOf(username))
//    				.setIssuedAt(new Date(System.currentTimeMillis()))
//    				.setExpiration(validity)//3 minute
//    				.signWith(getSignKey(),SignatureAlgorithm.HS256 )
//    				.compact();
    		
    		 return Jwts.builder()
    	                .setClaims(claims)
    	                .setSubject(username)
    	                .setIssuedAt(now)
    	                .setExpiration(validity)
    	                .signWith(SignatureAlgorithm.HS256, getSignKey())
    	                .compact();
    }
    

    // Get the signing key from the secret key
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Extract username from token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extract expiration date from token
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Extract specific claim from token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Extract all claims from token
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Check if token is expired
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Validate the token
//    public Boolean validateToken(String token, UserDetails userDetails) {
//        final String username = extractUsername(token);
//        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
//    }
    
    public Boolean validateToken(String token, UserDetails userDetails) {
       try {
    	   final String username = extractUsername(token);
           return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
	} catch (Exception e) {
		// TODO: handle exception
		 throw new CustomException("Expired or invalid JWT token", HttpStatus.UNAUTHORIZED);
	}
    }
    
    
   
   
    
//    public boolean validateToken(String token) {
//        try {
//          Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token);
//          return true;
//        } catch (JwtException | IllegalArgumentException e) {
//          throw new CustomException("Expired or invalid JWT token", HttpStatus.UNAUTHORIZED);
//        }
//      }
}
