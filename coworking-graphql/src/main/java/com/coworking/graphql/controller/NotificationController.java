package com.coworking.graphql.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;

import com.coworking.graphql.dto.NotificationInput;
import com.coworking.graphql.model.Notification;
import com.coworking.graphql.model.StatutNotification;
import com.coworking.graphql.repository.NotificationRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Controller
public class NotificationController {
	@Autowired
	private NotificationRepository notificationRepository;

	// Pour les subscriptions en temps réel
	private final Sinks.Many<Notification> notificationSink = 
	    Sinks.many().multicast().onBackpressureBuffer();

	// ========== QUERIES ==========

	@QueryMapping
	public List<Notification> notificationsByClient(@Argument Long clientId) {
	    return notificationRepository.findByClientIdOrderByDateCreationDesc(clientId);
	}

	@QueryMapping
	public List<Notification> notificationsNonLues(@Argument Long clientId) {
	    return notificationRepository.findByClientIdAndStatut(
	        clientId, 
	        StatutNotification.NON_LUE
	    );
	}

	@QueryMapping
	public Notification notificationById(@Argument Long id) {
	    return notificationRepository.findById(id).orElse(null);
	}

	// ========== MUTATIONS ==========

	@MutationMapping
	public Notification createNotification(@Argument NotificationInput input) {
	    Notification notification = new Notification();
	    notification.setTitre(input.getTitre());
	    notification.setMessage(input.getMessage());
	    notification.setType(input.getType());
	    notification.setClientId(input.getClientId());
	    notification.setStatut(StatutNotification.NON_LUE);
	    
	    Notification saved = notificationRepository.save(notification);
	    
	    // Émettre vers les abonnés WebSocket
	    notificationSink.tryEmitNext(saved);
	    
	    return saved;
	}

	@MutationMapping
	public Notification marquerNotificationLue(@Argument Long id) {
	    return notificationRepository.findById(id)
	        .map(notification -> {
	            notification.setStatut(StatutNotification.LUE);
	            return notificationRepository.save(notification);
	        })
	        .orElse(null);
	}

	@MutationMapping
	public Boolean deleteNotification(@Argument Long id) {
	    try {
	        notificationRepository.deleteById(id);
	        return true;
	    } catch (Exception e) {
	        return false;
	    }
	}

	@MutationMapping
	public Integer marquerToutesLues(@Argument Long clientId) {
	    List<Notification> notifications = 
	        notificationRepository.findByClientIdAndStatut(
	            clientId, 
	            StatutNotification.NON_LUE
	        );
	    
	    notifications.forEach(n -> n.setStatut(StatutNotification.LUE));
	    notificationRepository.saveAll(notifications);
	    
	    return notifications.size();
	}

	// ========== SUBSCRIPTIONS ==========

	@SubscriptionMapping
	public Flux<Notification> nouvelleNotification(@Argument Long clientId) {
	    return notificationSink.asFlux()
	        .filter(notification -> notification.getClientId().equals(clientId));
	}
}
