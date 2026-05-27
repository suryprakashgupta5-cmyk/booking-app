package com.artcode.booking.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {
	
	@Bean
	public CorsFilter corsFilter() { 

	    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();	
	    CorsConfiguration config = new CorsConfiguration();
	    config.setAllowCredentials(false); 
	    config.addAllowedHeader("*");	
	    config.addAllowedMethod("*");
	    config.addAllowedOrigin("http://localhost");
	    config.addAllowedOrigin("http://localhost:4200");
	   
	    config.addAllowedOrigin("http://localhost:5400");
	    config.addAllowedOrigin("http://192.168.1.192:4200");
	    config.addAllowedOrigin("http://192.168.1.49:4500");
	    config.addAllowedOrigin("http://192.168.1.151:4200");
	    config.addAllowedOrigin("http://192.168.1.147:4500");
	    config.addAllowedOrigin("http://wellnessapp.appdemo.in");
	    config.addAllowedOrigin("https://wellnessapp.appdemo.in");
	    config.addAllowedOrigin("http://wellnessapp.appdemo.in/");
	    config.addAllowedOrigin("https://wellnessapp.appdemo.in/");
	    config.addAllowedOrigin("http://app.schloss-warnsdorf.com/");
	    config.addAllowedOrigin("http://app.schloss-warnsdorf.com");
	    config.addAllowedOrigin("https://app.schloss-warnsdorf.com/");
	    config.addAllowedOrigin("https://app.schloss-warnsdorf.com");
	    source.registerCorsConfiguration("/**", config);
	    return new CorsFilter(source);
	}
	


	
}