package com.artcode.booking.app.fcm;

import org.springframework.stereotype.Service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

@Service
public class FirebaseMessagingServices {
	
	private final FirebaseMessaging firebaseMessaging;

    public FirebaseMessagingServices(FirebaseMessaging firebaseMessaging) {
        this.firebaseMessaging = firebaseMessaging;
    }


    public String sendNotification(String title,String body, String firebaseToken,String image) throws FirebaseMessagingException {

        Notification notification = Notification
                .builder()
                .setTitle(title)
                .setBody(body)
                .setImage(image)
                
                .build();

        Message message = Message
                .builder()
                .setToken(firebaseToken)
                .setNotification(notification)
                .build();

        return firebaseMessaging.send(message);
    }

}
