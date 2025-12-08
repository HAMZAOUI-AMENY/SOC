package com.coworking.graphql.repository;

import com.coworking.graphql.model.Notification;
import com.coworking.graphql.model.StatutNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Toutes les notifications d'un client
    List<Notification> findByClientId(Long clientId);
    
    // Notifications non lues d'un client
    List<Notification> findByClientIdAndStatut(Long clientId, StatutNotification statut);
    
    // Compter les notifications non lues
    int countByClientIdAndStatut(Long clientId, StatutNotification statut);
    
    // Notifications triées par date (plus récentes en premier)
    List<Notification> findByClientIdOrderByDateCreationDesc(Long clientId);
}