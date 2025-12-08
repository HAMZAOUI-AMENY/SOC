package com.coworking.soap;

import com.coworking.soap.service.SubscriptionServiceImpl;
import jakarta.xml.ws.Endpoint;

public class ServeurSubscriptionWS {
    public static void main(String[] args) {
        // Pour Docker, il faut écouter sur 0.0.0.0 et non localhost
        String url = "http://0.0.0.0:8081/SubscriptionWS";
        
        System.out.println("🚀 Démarrage du service SOAP...");
        Endpoint.publish(url, new SubscriptionServiceImpl());
        System.out.println("✅ Service SOAP SubscriptionWS déployé à : " + url);

        // --- AJOUT CRUCIAL POUR DOCKER ---
        // Empêche le main de se terminer, sinon le conteneur s'éteint.
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}