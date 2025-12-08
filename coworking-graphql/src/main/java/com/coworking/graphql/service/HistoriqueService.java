package com.coworking.graphql.service;

import com.coworking.graphql.model.HistoriqueReservation;
import com.coworking.graphql.model.StatutReservation;
import com.coworking.graphql.repository.HistoriqueReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime; // 👈 IMPORTANT
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

@Service
public class HistoriqueService {

    @Autowired
    private HistoriqueReservationRepository historiqueRepository;

    public HistoriqueReservation synchroniserReservation(Map<String, Object> data) {
        // Récupération ou création
        // On suppose qu'on se base sur une clé unique composite ou on crée toujours
        // Ici, pour simplifier la synchro, on crée une nouvelle entrée
        
        HistoriqueReservation historique = new HistoriqueReservation();
        
        // Mapping des champs simples
        historique.setClientId(((Number) data.get("clientId")).longValue());
        historique.setEspaceId(((Number) data.get("espaceId")).longValue());
        
        // --- CORRECTION DES DATES ---
        // On parse la String ISO-8601 (ex: "2023-12-05T09:00:00Z") directement en OffsetDateTime
        String debutStr = (String) data.get("debut");
        String finStr = (String) data.get("fin");
        
        if (debutStr != null) {
            historique.setDateDebut(OffsetDateTime.parse(debutStr)); // 👈 Utilise OffsetDateTime
        }
        if (finStr != null) {
            historique.setDateFin(OffsetDateTime.parse(finStr));     // 👈 Utilise OffsetDateTime
        }

        historique.setMontantTotal(((Number) data.get("montantTotal")).doubleValue());
        
        // Mapping des champs dénormalisés
        historique.setNomClient((String) data.get("nomClient"));
        historique.setPrenomClient((String) data.get("prenomClient"));
        historique.setNomEspace((String) data.get("nomEspace"));
        historique.setTypeEspace((String) data.get("typeEspace"));
        
        // Gestion du statut (Enum)
        String statutStr = (String) data.get("statut");
        if (statutStr != null) {
            historique.setStatut(StatutReservation.valueOf(statutStr));
        }

        return historiqueRepository.save(historique);
    }
}