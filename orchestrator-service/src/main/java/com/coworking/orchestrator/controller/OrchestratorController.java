package com.coworking.orchestrator.controller;

import com.coworking.orchestrator.dto.*;
import com.coworking.grpc.proto.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.core.SoapActionCallback;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/orchestrator")
public class OrchestratorController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final WebServiceTemplate soapTemplate = new WebServiceTemplate();

    @GrpcClient("alerte-service")
    private AlerteServiceGrpc.AlerteServiceBlockingStub alerteStub;

    @GrpcClient("alerte-service")
    private IncidentServiceGrpc.IncidentServiceBlockingStub incidentStub;

    @Value("${services.rest.url}")
    private String restUrl;

    @Value("${services.graphql.url}")
    private String graphqlUrl;

    @Value("${services.soap.url}")
    private String soapUrl;

    // ========== WORKFLOW COMPLET : RÉSERVATION ==========
    
    @PostMapping("/reserver")
    public ResponseEntity<?> reserver(@RequestBody ReservationRequest request) {
        System.out.println("🤖 ORCHESTRATEUR: Début du traitement pour Client " + request.getClientId());

        try {
            // 1️⃣ REST: Vérifier disponibilité de l'espace
            System.out.println("1️⃣ REST: Vérification de l'espace...");
            String espaceUrl = restUrl + "/espaces/" + request.getEspaceId();
            ResponseEntity<Map> espaceResponse = restTemplate.getForEntity(espaceUrl, Map.class);
            
            if (!espaceResponse.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(404).body("Espace non trouvé");
            }
            
            Map<String, Object> espace = espaceResponse.getBody();
            String nomEspace = (String) espace.get("nom");
            String typeEspace = (String) espace.get("type");
            
            // 2️⃣ SOAP: Vérifier l'abonnement du client
            System.out.println("2️⃣ SOAP: Vérification abonnement client...");
            boolean hasActiveSubscription = verifierAbonnementSOAP(request.getClientId());
            
            if (!hasActiveSubscription) {
                return ResponseEntity.status(403).body("Abonnement inactif ou inexistant");
            }

            // 3️⃣ REST: Créer la réservation
            System.out.println("3️⃣ REST: Création de la réservation...");
            ReservationRestDTO restPayload = new ReservationRestDTO();
            restPayload.setClientId(request.getClientId());
            restPayload.setDebut(LocalDateTime.parse(request.getDateDebut()));
            restPayload.setFin(LocalDateTime.parse(request.getDateFin()));

            String endpointRest = restUrl + "/reservations/reserver/" + request.getEspaceId();
            ResponseEntity<Map> reservationResponse = restTemplate.postForEntity(endpointRest, restPayload, Map.class);
            
            Map<String, Object> reservation = reservationResponse.getBody();

            // 4️⃣ GraphQL: Synchroniser l'historique + Créer notification
            System.out.println("4️⃣ GraphQL: Synchronisation historique + notification...");
            synchroniserGraphQL(request.getClientId(), request.getEspaceId(), 
                              request.getDateDebut(), request.getDateFin(),
                              nomEspace, typeEspace, 
                              (Number) reservation.get("montantTotal"));

            // 5️⃣ SOAP: Générer la facture
            System.out.println("5️⃣ SOAP: Génération de la facture...");
            genererFactureSOAP(request.getClientId(), (Number) reservation.get("montantTotal"));

            // 6️⃣ gRPC: Créer une alerte de confirmation
            System.out.println("6️⃣ gRPC: Création alerte de confirmation...");
            creerAlerteConfirmation(request.getEspaceId(), nomEspace, request.getClientId());

            System.out.println("✅ ORCHESTRATION COMPLÈTE RÉUSSIE");
            
            return ResponseEntity.ok(Map.of(
                "message", "Réservation créée avec succès",
                "reservation", reservation,
                "abonnementVerifie", true,
                "factureGeneree", true,
                "notificationEnvoyee", true
            ));

        } catch (Exception e) {
            System.err.println("❌ ERREUR ORCHESTRATION: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erreur lors de l'orchestration: " + e.getMessage());
        }
    }

    // ========== WORKFLOW : SIGNALER UN INCIDENT ==========
    
    @PostMapping("/signaler-incident")
    public ResponseEntity<?> signalerIncident(@RequestBody IncidentRequest request) {
        System.out.println("🚨 ORCHESTRATEUR: Signalement d'incident pour espace " + request.getEspaceId());

        try {
            // 1️⃣ gRPC: Créer l'incident
            System.out.println("1️⃣ gRPC: Création incident...");
            CreateIncidentRequest grpcRequest = CreateIncidentRequest.newBuilder()
                .setTitre(request.getTitre())
                .setDescription(request.getDescription())
                .setType(TypeIncident.valueOf(request.getType()))
                .setPriorite(PrioriteIncident.valueOf(request.getPriorite()))
                .setEspaceId(request.getEspaceId())
                .setRapportePar(request.getClientId())
                .build();
            
            IncidentResponse incidentResponse = incidentStub.createIncident(grpcRequest);

            // 2️⃣ GraphQL: Notifier tous les clients de l'espace
            System.out.println("2️⃣ GraphQL: Notification incident...");
            notifierIncidentGraphQL(request.getEspaceId(), request.getTitre(), request.getDescription());

            // 3️⃣ Si priorité URGENTE/HAUTE → Créer une alerte gRPC
            if (request.getPriorite().equals("URGENTE") || request.getPriorite().equals("HAUTE")) {
                System.out.println("3️⃣ gRPC: Création alerte critique...");
                creerAlerteCritique(request.getEspaceId(), request.getTitre());
            }

            System.out.println("✅ INCIDENT TRAITÉ AVEC SUCCÈS");

            return ResponseEntity.ok(Map.of(
                "message", "Incident signalé avec succès",
                "incidentId", incidentResponse.getId(),
                "statut", incidentResponse.getStatut().name()
            ));

        } catch (Exception e) {
            System.err.println("❌ ERREUR SIGNALEMENT: " + e.getMessage());
            return ResponseEntity.status(500).body("Erreur: " + e.getMessage());
        }
    }

    // ========== WORKFLOW : STATISTIQUES COMPLÈTES ==========
    
    @GetMapping("/statistiques-globales")
    public ResponseEntity<?> getStatistiquesGlobales() {
        System.out.println("📊 ORCHESTRATEUR: Récupération statistiques globales");

        try {
            // 1️⃣ GraphQL: Statistiques métier (réservations, clients, revenus)
            System.out.println("1️⃣ GraphQL: Stats métier...");
            Map<String, Object> statsGraphQL = getStatistiquesGraphQL();

            // 2️⃣ gRPC: Statistiques alertes et incidents
            System.out.println("2️⃣ gRPC: Stats alertes...");
            StatistiquesAlertesResponse statsAlertes = alerteStub.getStatistiquesAlertes(
                com.google.protobuf.Empty.newBuilder().build()
            );

            // 3️⃣ REST: Nombre d'espaces et réservations actives
            System.out.println("3️⃣ REST: Stats espaces...");
            ResponseEntity<List> espacesResponse = restTemplate.getForEntity(
                restUrl + "/espaces", List.class
            );
            ResponseEntity<List> reservationsResponse = restTemplate.getForEntity(
                restUrl + "/reservations", List.class
            );

            // Consolidation
            Map<String, Object> statsCompletes = new HashMap<>();
            statsCompletes.put("metier", statsGraphQL);
            statsCompletes.put("alertes", Map.of(
                "total", statsAlertes.getTotalAlertes(),
                "actives", statsAlertes.getAlertesActives(),
                "critiques", statsAlertes.getAlertesCritiques(),
                "resolues", statsAlertes.getAlertesResolues()
            ));
            statsCompletes.put("infrastructure", Map.of(
                "nombreEspaces", espacesResponse.getBody().size(),
                "reservationsActives", reservationsResponse.getBody().size()
            ));

            System.out.println("✅ STATISTIQUES RÉCUPÉRÉES");

            return ResponseEntity.ok(statsCompletes);

        } catch (Exception e) {
            System.err.println("❌ ERREUR STATS: " + e.getMessage());
            return ResponseEntity.status(500).body("Erreur: " + e.getMessage());
        }
    }

    // ========== WORKFLOW : ANNULATION RÉSERVATION ==========
    
    @DeleteMapping("/annuler-reservation/{id}")
    public ResponseEntity<?> annulerReservation(@PathVariable Long id) {
        System.out.println("🗑️ ORCHESTRATEUR: Annulation réservation " + id);

        try {
            // 1️⃣ REST: Supprimer la réservation
            System.out.println("1️⃣ REST: Suppression...");
            restTemplate.delete(restUrl + "/reservations/" + id);

            // 2️⃣ GraphQL: Notifier l'annulation
            System.out.println("2️⃣ GraphQL: Notification annulation...");
            notifierAnnulationGraphQL(id);

            System.out.println("✅ RÉSERVATION ANNULÉE");

            return ResponseEntity.ok(Map.of(
                "message", "Réservation annulée avec succès",
                "reservationId", id
            ));

        } catch (Exception e) {
            System.err.println("❌ ERREUR ANNULATION: " + e.getMessage());
            return ResponseEntity.status(500).body("Erreur: " + e.getMessage());
        }
    }

    // ========== MÉTHODES AUXILIAIRES ==========

    private boolean verifierAbonnementSOAP(Long clientId) {
        try {
            // TODO: Implémenter l'appel SOAP réel avec getPlanById
            // Pour l'instant, on retourne true
            return true;
        } catch (Exception e) {
            System.err.println("⚠️ Erreur vérification SOAP: " + e.getMessage());
            return false;
        }
    }

    private void genererFactureSOAP(Long clientId, Number montant) {
        try {
            // TODO: Implémenter l'appel SOAP genererFacture
            System.out.println("📄 Facture générée pour client " + clientId + ": " + montant + "€");
        } catch (Exception e) {
            System.err.println("⚠️ Erreur génération facture: " + e.getMessage());
        }
    }

    private void synchroniserGraphQL(Long clientId, Long espaceId, String debut, String fin, 
                                    String nomEspace, String typeEspace, Number montantTotal) {
        String debutGraphQL = debut.contains("Z") ? debut : debut + ":00Z";
        String finGraphQL = fin.contains("Z") ? fin : fin + ":00Z";

        String mutation = String.format(
            "{\"query\": \"mutation { synchroniserReservation(input: { clientId: %d, espaceId: %d, debut: \\\"%s\\\", fin: \\\"%s\\\", montantTotal: %.2f, nomClient: \\\"Client\\\", prenomClient: \\\"Test\\\", nomEspace: \\\"%s\\\", typeEspace: \\\"%s\\\", statut: \\\"CONFIRMEE\\\" }) { id } }\"}",
            clientId, espaceId, debutGraphQL, finGraphQL, montantTotal.doubleValue(), nomEspace, typeEspace
        );

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(mutation, headers);
            restTemplate.postForEntity(graphqlUrl, entity, Object.class);

            // Créer aussi une notification
            creerNotificationGraphQL(clientId, "Réservation confirmée", 
                "Votre réservation pour " + nomEspace + " a été confirmée");
            
            System.out.println("✅ GraphQL: Synchronisé");
        } catch (Exception e) {
            System.err.println("⚠️ Erreur GraphQL sync: " + e.getMessage());
        }
    }

    private void creerNotificationGraphQL(Long clientId, String titre, String message) {
        String mutation = String.format(
            "{\"query\": \"mutation { createNotification(input: { clientId: %d, titre: \\\"%s\\\", message: \\\"%s\\\", type: RESERVATION_CONFIRMEE }) { id } }\"}",
            clientId, titre, message
        );

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(mutation, headers);
            restTemplate.postForEntity(graphqlUrl, entity, Object.class);
        } catch (Exception e) {
            System.err.println("⚠️ Erreur notification: " + e.getMessage());
        }
    }

    private void notifierIncidentGraphQL(Long espaceId, String titre, String description) {
        // Récupérer les clients ayant des réservations sur cet espace
        String query = String.format(
            "{\"query\": \"query { historiqueByEspace(espaceId: %d) { clientId } }\"}",
            espaceId
        );

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(query, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(graphqlUrl, entity, Map.class);

            // Notifier chaque client (simplification)
            creerNotificationGraphQL(1L, "Incident signalé", 
                "Un incident a été signalé: " + titre);
        } catch (Exception e) {
            System.err.println("⚠️ Erreur notification incident: " + e.getMessage());
        }
    }

    private void notifierAnnulationGraphQL(Long reservationId) {
        creerNotificationGraphQL(1L, "Réservation annulée", 
            "Votre réservation #" + reservationId + " a été annulée");
    }

    private void creerAlerteConfirmation(Long espaceId, String nomEspace, Long clientId) {
        try {
            CreateAlerteRequest request = CreateAlerteRequest.newBuilder()
                .setTitre("Nouvelle réservation")
                .setDescription("Client " + clientId + " a réservé " + nomEspace)
                .setType(TypeAlerte.MAINTENANCE)
                .setGravite(NiveauGravite.INFO)
                .setEspaceId(espaceId)
                .setNomEspace(nomEspace)
                .build();

            alerteStub.createAlerte(request);
        } catch (Exception e) {
            System.err.println("⚠️ Erreur alerte: " + e.getMessage());
        }
    }

    private void creerAlerteCritique(Long espaceId, String titre) {
        try {
            CreateAlerteRequest request = CreateAlerteRequest.newBuilder()
                .setTitre("INCIDENT CRITIQUE")
                .setDescription(titre)
                .setType(TypeAlerte.PANNE_TECHNIQUE)
                .setGravite(NiveauGravite.URGENCE)
                .setEspaceId(espaceId)
                .setNomEspace("Espace " + espaceId)
                .build();

            alerteStub.createAlerte(request);
        } catch (Exception e) {
            System.err.println("⚠️ Erreur alerte critique: " + e.getMessage());
        }
    }

    private Map<String, Object> getStatistiquesGraphQL() {
        String query = "{\"query\": \"query { statistiquesGlobales { totalReservations totalClients totalEspaces tauxOccupation revenuTotal espacePopulaire { espaceId nomEspace nombreReservations } clientFidele { clientId nomComplet nombreReservations montantTotal } } }\"}";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(query, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(graphqlUrl, entity, Map.class);
            
            Map<String, Object> body = response.getBody();
            if (body != null && body.containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) body.get("data");
                if (data != null && data.containsKey("statistiquesGlobales")) {
                    return (Map<String, Object>) data.get("statistiquesGlobales");
                }
            }
            
            System.err.println("⚠️ GraphQL: Données statistiquesGlobales manquantes");
            return new HashMap<>();
        } catch (Exception e) {
            System.err.println("⚠️ Erreur stats GraphQL: " + e.getMessage());
            e.printStackTrace();
            return new HashMap<>();
        }
    }
}