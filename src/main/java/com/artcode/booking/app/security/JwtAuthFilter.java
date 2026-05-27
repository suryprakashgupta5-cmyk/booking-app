package com.artcode.booking.app.security;

import java.io.IOException;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.artcode.booking.app.user.User;
import com.artcode.booking.app.user.UserRepository;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{

	 
	    private final JwtService jwtService; 
	  
	   
	    private final UsersService usersService; 
	    
	    
	    private final UserRepository userRepository;
	  
	   
	    
	    
	    public JwtAuthFilter(JwtService jwtService, UsersService usersService, UserRepository userRepository) {
			super();
			this.jwtService = jwtService;
			this.usersService = usersService;
			this.userRepository = userRepository;
		}




		protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
				FilterChain filterChain) throws ServletException, IOException {
 			String authHeader = request.getHeader("Authorization"); 
	        String token = null; 
	        String username = null; 
	        String role = null; 
	        UserDetails userDetails = null;
	        

			try {
				  if (authHeader != null && authHeader.startsWith("Bearer")) { 
			            token = authHeader.substring(7); 
			            username = jwtService.extractUsername(token); 
			            role = jwtService.extractClaim(token, claims -> claims.get("roles", String.class));
			        
			        } 
			  
			        if (role !=null && username != null && SecurityContextHolder.getContext().getAuthentication() == null) { 
			        Optional<User> user = this.userRepository.findByEmailAndTypeAndIsDeleted(username,role, false);
			        	 userDetails = usersService.loadUserByUsername(username); 
			        	 if (jwtService.validateToken(token, userDetails)) { 
			                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()); 
			                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); 
			                SecurityContextHolder.getContext().setAuthentication(authToken); 
			            } 
			        } 

			} catch (ExpiredJwtException | IllegalArgumentException ex) {
				// this is very important, since it guarantees the user is not authenticated at
				// all
				ex.printStackTrace();
				SecurityContextHolder.clearContext();
				response.sendError(HttpStatus.UNAUTHORIZED.value(), "Expired or invalid JWT token");
				return;
			} catch (Exception ex) {
				ex.printStackTrace();
				SecurityContextHolder.clearContext();
				response.sendError(HttpStatus.UNAUTHORIZED.value(), ex.getMessage());
				return;
			}
	        
	        filterChain.doFilter(request, response); 
			
		}  
	    
	    	 


	    
	    
	    
	    
	    
	    
}

