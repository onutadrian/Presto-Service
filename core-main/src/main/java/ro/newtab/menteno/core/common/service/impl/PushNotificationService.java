package ro.newtab.menteno.core.common.service.impl;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

public class PushNotificationService {
    public String sendNotification(String title, String body, String token) throws Exception {
        Message message = Message.builder()
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setToken(token)
                .build();

        return FirebaseMessaging.getInstance().send(message);
    }
}

