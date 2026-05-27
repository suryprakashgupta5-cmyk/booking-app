package com.artcode.booking.app.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfig {

	@Autowired
	private JwtAuthFilter authFilter;

	@Autowired
	private UsersService userDetailService;
	
	
	private static final Logger log = LoggerFactory.getLogger(WebSecurityConfig.class);

	
	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}



	
	@Bean
	 public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
       log.info("WebSecurityConfig :: filterChain method with http request payload {}", http);

       http
           .csrf(AbstractHttpConfigurer::disable)
           .cors(Customizer.withDefaults())  // Apply default CORS settings
           .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Use stateless session
           .authorizeHttpRequests(auth -> auth
               .requestMatchers("/user/signup", "/users/**", "/swagger-ui.html", "/swagger-ui/index.html","/profession/get-all",
            		   

                                "/swagger-ui/**", "/swagger-config","/login/forget-password", "/login/login-for-admin","/login/login-for-business-and-client","/login/verify-otp", "/swagger-resources/**",
                                "/save/save-user","/login/set-new-password","/blog/get-all","/login/login-for-guest",
                                
                       "/contact-us/get-all-contact-us",
                                "/terms-and-condition/get-all-terms-and-condition",
                               
                                "/refresh-token/refreshtoken","/terms-and-condition/get-all","/privacy-policy/get-all-privacy-policy","user/update-rating-by-userId","/login/login-for-mobile","/user/register-user","/user/register-user-v1","/v2/api-docs", "/v3/api-docs/**", "/webjars/**", "/public")
               .permitAll()  // Allow the listed endpoints without authentication
               .anyRequest().authenticated()  // All other requests must be authenticated
           )
           .authenticationProvider(authenticationProvider())  // Custom authentication provider
           .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);  // Add custom auth filter

       return http.build();
   }
	
	

	public WebSecurityCustomizer webSecurityCustomizer() throws Exception {
		// Allow swagger to be accessed without authentication
		return (web) -> web.ignoring()
				// Allow swagger to be accessed without authentication
				.requestMatchers("/v2/api-docs")//
				.requestMatchers("/swagger-resources/**")//
				.requestMatchers("/swagger-ui.html")//
				.requestMatchers("/swagger-ui/**").requestMatchers("/swagger-ui/index.html")
				.requestMatchers("/configuration/**")//
				.requestMatchers("/webjars/**")//
				
				
				//.requestMatchers("/games/get-all-open-games")
				.requestMatchers("/terms-and-condition/get-all-terms-and-condition")
				.requestMatchers("/privacy-policy/get-all")
				.requestMatchers("/blog/get-all")
				.requestMatchers("user/update-rating-by-userId")
				.requestMatchers("/login/login-for-mobile")
				.requestMatchers("/refresh-token/refreshtoken")
				.requestMatchers("/login/login-for-admin")
				
				.requestMatchers("/login/forget-password")
				.requestMatchers("/login/verify-otp")
				.requestMatchers("/login/set-new-password")
				
				 .requestMatchers("/privacy-policy/get-all-privacy-policy")
				 .requestMatchers("/login/login-for-guest")
				.requestMatchers("/user/register-user")
				 
				.requestMatchers("/terms-and-condition/get-all-terms-and-condition")
				 .requestMatchers("/contact-us/get-all-contact-us")
				.requestMatchers("/refresh-token/refreshtoken")
				.requestMatchers("/swagger-ui/index.html")
				.requestMatchers("/v3/api-docs/**").requestMatchers("/v3/api-docs/swagger-config")
				.requestMatchers("/by-code")

				// Un-secure H2 Database (for testing purposes, H2 console shouldn't be
				// unprotected in production)
				.and().ignoring().requestMatchers("/h2-console/**/**");
	}


	@Bean
	public DaoAuthenticationProvider authenticationProvider() throws IOException {
		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
		authProvider.setUserDetailsService(userDetailService);
		authProvider.setPasswordEncoder(passwordEncoder()); // Use your password encoder here
		return authProvider;
	}

	@Bean
	public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

}
