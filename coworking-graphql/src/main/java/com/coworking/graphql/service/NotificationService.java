package com.coworking.graphql.service;

import com.coworking.graphql.model.Notification;
import com.coworking.graphql.model.TypeNotification;
import com.coworking.graphql.model.StatutNotification;
import com.coworking.graphql.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime; // 👈 IMPORTANT

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public Notification createNotification(String titre, String message, TypeNotification type, Long clientId) {
        Notification notification = new Notification();
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setType(type);
        notification.setClientId(clientId);
        notification.setStatut(StatutNotification.NON_LUE);
        
        // 👈 CORRECTION : Utiliser OffsetDateTime.now()
        notification.setDateCreation(OffsetDateTime.now()); 
        
        return notificationRepository.save(notification);
    }
}