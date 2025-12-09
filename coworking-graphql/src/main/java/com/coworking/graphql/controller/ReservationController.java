// File: ReservationController.java (NOUVEAU)

package com.coworking.graphql.controller;

import com.coworking.graphql.model.CreneauDisponible;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestTemplate; // Nécessaire pour l'appel REST
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

@Controller
public class ReservationController {
    
    // NOTE : Assurez-vous que cette URL correspond à la configuration de votre service REST
    // et qu'elle est bien définie dans votre configuration (application.properties/yml)
    private final String restServiceUrl = "http://coworking-rest:8082/api/v1"; 
    private final RestTemplate restTemplate = new RestTemplate();
    
    /**
     * Résolveur de Query : creneauxDisponibles
     * Appelle le service REST (coworking-rest) pour obtenir les disponibilités.
     */
    @QueryMapping
    public List<CreneauDisponible> creneauxDisponibles(
        @Argument OffsetDateTime dateDebut, 
        @Argument OffsetDateTime dateFin
    ) {
        System.out.println("🤖 GRAPHQL: Recherche des créneaux de " + dateDebut + " à " + dateFin);
        
        // Construction de l'URL d'appel REST (Ex: GET /espaces/disponibles?debut=...&fin=...)
        String url = String.format(
            "%s/espaces/disponibles?debut=%s&fin=%s", 
            restServiceUrl, 
            dateDebut.toString(), // Les OffsetDateTime sont passés en ISO 8601 (avec fuseau)
            dateFin.toString()
        );
        
        try {
            // Appel REST et conversion en List<CreneauDisponible>
            ResponseEntity<List<CreneauDisponible>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CreneauDisponible>>() {} // Permet de récupérer List<DTO>
            );
            
            // Retourne la liste (ou une liste vide si la réponse est vide)
            return response.getBody() != null ? response.getBody() : Collections.emptyList();
            
        } catch (Exception e) {
            // Important : En cas d'échec de l'appel REST (service non joignable, erreur 500...),
            // on retourne une liste vide pour respecter le contrat [CreneauDisponible!]!
            System.err.println("❌ Erreur lors de l'appel REST pour les créneaux disponibles: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}