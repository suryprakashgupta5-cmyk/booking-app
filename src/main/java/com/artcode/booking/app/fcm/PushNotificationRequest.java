package com.artcode.booking.app.fcm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PushNotificationRequest {

	private String title;

	private String body;

//	private String image;
//
//	private List<String> listofDocument;

}