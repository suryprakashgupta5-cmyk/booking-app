package com.artcode.booking.app.fcm;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;

@Configuration
public class FirebaseMessagingConfig {


	private static final Logger log = LoggerFactory.getLogger(FirebaseMessagingConfig.class);
	 
	// The path to the Firebase service account file within the resources directory
	private static final String SERVICE_ACCOUNT_PATH = "/booking-app-account-service.json";
 
	@Bean
	public FirebaseApp firebaseApp() throws IOException {
		List<FirebaseApp> firebaseApps = FirebaseApp.getApps();
 
		// Check if FirebaseApp is already initialized
		if (firebaseApps != null && !firebaseApps.isEmpty()) {
			log.info("FirebaseApp already initialized: {}", firebaseApps.get(0).getName());
			return FirebaseApp.getInstance();
		}
 
		// Load the credentials from the classpath
		try (InputStream serviceAccount = FirebaseMessagingConfig.class.getResourceAsStream(SERVICE_ACCOUNT_PATH)) {
			if (serviceAccount == null) {
				throw new IOException("Firebase service account file not found at " + SERVICE_ACCOUNT_PATH);
			}
 
			// Build Firebase options with credentials from the service account JSON
			FirebaseOptions options = FirebaseOptions.builder()
					.setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
 
			// Initialize the FirebaseApp with the provided options
			FirebaseApp firebaseApp = FirebaseApp.initializeApp(options);
			log.info("FirebaseApp initialized successfully: {}", firebaseApp.getName());
 
			return firebaseApp;
		}
	}
 
	// Define the FirebaseMessaging bean
	@Bean
	public FirebaseMessaging firebaseMessaging(FirebaseApp firebaseApp) {
		return FirebaseMessaging.getInstance(firebaseApp);
	}
 

}
