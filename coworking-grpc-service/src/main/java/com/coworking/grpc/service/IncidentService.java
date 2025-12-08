package com.coworking.grpc.service;

import com.coworking.grpc.model.*;
import com.coworking.grpc.repository.IncidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class IncidentService {

    @Autowired
    private IncidentRepository incidentRepository;

    /**
     * Créer un nouvel incident
     */
    public Incident creerIncident(
        String titre,
        String description,
        TypeIncident type,
        PrioriteIncident priorite,
        Long espaceId,
        Long rapportePar
    ) {
        Incident incident = new Incident();
        incident.setTitre(titre);
        incident.setDescription(description);
        incident.setType(type);
        incident.setPriorite(priorite);
        incident.setStatut(StatutIncident.OUVERT);
        incident.setEspaceId(espaceId);
        incident.setRapportePar(rapportePar);
        incident.setDateCreation(LocalDateTime.now());
        
        return incidentRepository.save(incident);
    }

    /**
     * Récupérer un incident par ID
     */
    public Optional<Incident> getIncidentById(Long id) {
        return incidentRepository.findById(id);
    }

    /**
     * Lister tous les incidents
     */
    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    /**
     * Lister les incidents par statut
     */
    public List<Incident> getIncidentsByStatut(StatutIncident statut) {
        return incidentRepository.findByStatut(statut);
    }

    /**
     * Lister les incidents par priorité
     */
    public List<Incident> getIncidentsByPriorite(PrioriteIncident priorite) {
        return incidentRepository.findByPriorite(priorite);
    }

    /**
     * Lister les incidents par espace
     */
    public List<Incident> getIncidentsByEspace(Long espaceId) {
        return incidentRepository.findByEspaceIdOrderByDateCreationDesc(espaceId);
    }

    /**
     * Lister les incidents rapportés par un utilisateur
     */
    public List<Incident> getIncidentsByRapporteur(Long rapportePar) {
        return incidentRepository.findByRapporteParOrderByDateCreationDesc(rapportePar);
    }

    /**
     * Mettre à jour le statut d'un incident
     */
    public Optional<Incident> updateStatut(Long id, StatutIncident nouveauStatut, String commentaire) {
        return incidentRepository.findById(id).map(incident -> {
            incident.setStatut(nouveauStatut);
            
            if (commentaire != null && !commentaire.isEmpty()) {
                String ancienCommentaire = incident.getCommentaireResolution();
                if (ancienCommentaire != null) {
                    incident.setCommentaireResolution(ancienCommentaire + "\n" + commentaire);
                } else {
                    incident.setCommentaireResolution(commentaire);
                }
            }
            
            if (nouveauStatut == StatutIncident.RESOLU && incident.getDateResolution() == null) {
                incident.setDateResolution(LocalDateTime.now());
            }
            
            return incidentRepository.save(incident);
        });
    }

    /**
     * Résoudre un incident
     */
    public Optional<Incident> resolveIncident(Long id, String solution) {
        return incidentRepository.findById(id).map(incident -> {
            incident.setStatut(StatutIncident.RESOLU);
            incident.setDateResolution(LocalDateTime.now());
            incident.setCommentaireResolution(solution);
            return incidentRepository.save(incident);
        });
    }

    /**
     * Obtenir les incidents urgents ouverts
     */
    public List<Incident> getIncidentsUrgentsOuverts() {
        return incidentRepository.findIncidentsUrgentsOuverts();
    }

    /**
     * Obtenir les statistiques des incidents
     */
    public Map<String, Object> getStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total incidents
        stats.put("totalIncidents", incidentRepository.count());
        
        // Incidents par statut
        stats.put("incidentsOuverts", incidentRepository.countByStatut(StatutIncident.OUVERT));
        stats.put("incidentsEnTraitement", incidentRepository.countByStatut(StatutIncident.EN_TRAITEMENT));
        stats.put("incidentsResolus", incidentRepository.countByStatut(StatutIncident.RESOLU));
        
        // Statistiques par type
        Map<String, Long> parType = new HashMap<>();
        incidentRepository.countByType().forEach(row -> {
            parType.put(((TypeIncident) row[0]).name(), (Long) row[1]);
        });
        stats.put("incidentsParType", parType);
        
        return stats;
    }

    /**
     * Créer plusieurs incidents en masse (pour batch processing)
     */
    public List<Incident> creerIncidentsEnMasse(List<Incident> incidents) {
        return incidentRepository.saveAll(incidents);
    }
}