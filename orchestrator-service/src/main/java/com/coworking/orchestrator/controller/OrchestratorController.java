package com.coworking.orchestrator.controller;

import com.coworking.orchestrator.dto.ReservationRequest;
import com.coworking.orchestrator.dto.ReservationRestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/orchestrator")
public class OrchestratorController {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${services.rest.url}")
    private String restUrl;

    @Value("${services.graphql.url}")
    private String graphqlUrl;

    @PostMapping("/reserver")
    public ResponseEntity<?> reserver(@RequestBody ReservationRequest request) {
        System.out.println("🤖 ORCHESTRATEUR: Début du traitement pour Client " + request.getClientId());

        // --- ÉTAPE 1 : REST (Création Réservation) ---
        System.out.println("1️⃣ REST: Appel au service de réservation...");
        
        ReservationRestDTO restPayload = new ReservationRestDTO();
        restPayload.setClientId(request.getClientId());
        restPayload.setDebut(LocalDateTime.parse(request.getDateDebut())); 
        restPayload.setFin(LocalDateTime.parse(request.getDateFin()));

        String endpointRest = restUrl + "/reservations/reserver/" + request.getEspaceId();
        
        ResponseEntity<Object> responseRest;
        try {
            responseRest = restTemplate.postForEntity(endpointRest, restPayload, Object.class);
            System.out.println("✅ REST: Réponse reçue : " + responseRest.getStatusCode());
        } catch (Exception e) {
             System.err.println("❌ ERREUR REST: " + e.getMessage());
             return ResponseEntity.status(500).body("Erreur Service REST: " + e.getMessage());
        }

        // --- ÉTAPE 2 : GraphQL (Notification Dashboard) ---
        if (responseRest.getStatusCode().is2xxSuccessful()) {
            System.out.println("2️⃣ GraphQL: Synchronisation...");
            notifyGraphQL(request.getClientId(), request.getEspaceId(), request.getDateDebut(), request.getDateFin());
        }

        return ResponseEntity.ok(responseRest.getBody());
    }

 // Dans OrchestratorController.java

    private void notifyGraphQL(Long clientId, Long espaceId, String debut, String fin) {
        
        // --- CORRECTION : Formatage des dates pour GraphQL (RFC3339) ---
        // On ajoute ":00Z" pour indiquer les secondes et le fuseau UTC si absents
        String debutGraphQL = debut.contains("Z") ? debut : debut + ":00Z";
        String finGraphQL = fin.contains("Z") ? fin : fin + ":00Z";

        // On utilise ces nouvelles variables dans le String.format
        String query = String.format(
            "{\"query\": \"mutation { synchroniserReservation(input: { clientId: %d, espaceId: %d, debut: \\\"%s\\\", fin: \\\"%s\\\", montantTotal: 100.0, nomClient: \\\"Test\\\", prenomClient: \\\"Orchestrator\\\", nomEspace: \\\"Espace Test\\\", typeEspace: \\\"BUREAU\\\", statut: \\\"CONFIRMEE\\\" }) { id } }\"}",
            clientId, 
            espaceId, 
            debutGraphQL, // <--- Utiliser la version corrigée
            finGraphQL    // <--- Utiliser la version corrigée
        );

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(query, headers);

            restTemplate.postForEntity(graphqlUrl, entity, Object.class);
            
            System.out.println("✅ GraphQL: Notifié avec succès.");
        } catch (Exception e) {
            System.err.println("⚠️ Erreur GraphQL: " + e.getMessage());
            // Pour débugger, affichez la requête générée en cas d'erreur
            System.err.println("🔍 Query envoyée : " + query);
        }
    }
} // <--- C'est cette accolade qui manquait probablement !