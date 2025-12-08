package com.coworking.grpc.service;

import com.coworking.grpc.model.*;
import com.coworking.grpc.repository.AlerteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AlerteService {

    @Autowired
    private AlerteRepository alerteRepository;

    /**
     * Créer une nouvelle alerte
     */
    public Alerte creerAlerte(
        String titre, 
        String description, 
        TypeAlerte type,
        NiveauGravite gravite,
        Long espaceId,
        String nomEspace
    ) {
        Alerte alerte = new Alerte();
        alerte.setTitre(titre);
        alerte.setDescription(description);
        alerte.setType(type);
        alerte.setGravite(gravite);
        alerte.setStatut(StatutAlerte.ACTIVE);
        alerte.setEspaceId(espaceId);
        alerte.setNomEspace(nomEspace);
        alerte.setDateCreation(LocalDateTime.now());
        
        return alerteRepository.save(alerte);
    }

    /**
     * Récupérer une alerte par ID
     */
    public Optional<Alerte> getAlerteById(Long id) {
        return alerteRepository.findById(id);
    }

    /**
     * Lister toutes les alertes
     */
    public List<Alerte> getAllAlertes() {
        return alerteRepository.findAll();
    }

    /**
     * Lister les alertes par statut
     */
    public List<Alerte> getAlertesByStatut(StatutAlerte statut) {
        return alerteRepository.findByStatutOrderByDateCreationDesc(statut);
    }

    /**
     * Lister les alertes par gravité
     */
    public List<Alerte> getAlertesByGravite(NiveauGravite gravite) {
        return alerteRepository.findByGravite(gravite);
    }

    /**
     * Lister les alertes par espace
     */
    public List<Alerte> getAlertesByEspace(Long espaceId) {
        return alerteRepository.findByEspaceIdOrderByDateCreationDesc(espaceId);
    }

    /**
     * Résoudre une alerte
     */
    public Optional<Alerte> resolveAlerte(Long id, String commentaire) {
        return alerteRepository.findById(id).map(alerte -> {
            alerte.setStatut(StatutAlerte.RESOLUE);
            alerte.setDateResolution(LocalDateTime.now());
            alerte.setCommentaireResolution(commentaire);
            return alerteRepository.save(alerte);
        });
    }

    /**
     * Archiver une alerte
     */
    public Optional<Alerte> archiverAlerte(Long id) {
        return alerteRepository.findById(id).map(alerte -> {
            alerte.setStatut(StatutAlerte.ARCHIVEE);
            return alerteRepository.save(alerte);
        });
    }

    /**
     * Mettre à jour le statut d'une alerte
     */
    public Optional<Alerte> updateStatut(Long id, StatutAlerte nouveauStatut) {
        return alerteRepository.findById(id).map(alerte -> {
            alerte.setStatut(nouveauStatut);
            if (nouveauStatut == StatutAlerte.RESOLUE && alerte.getDateResolution() == null) {
                alerte.setDateResolution(LocalDateTime.now());
            }
            return alerteRepository.save(alerte);
        });
    }

    /**
     * Obtenir les alertes critiques actives (pour streaming)
     */
    public List<Alerte> getAlertesCritiquesActives() {
        return alerteRepository.findByStatutAndGraviteGreaterThanEqual(
            StatutAlerte.ACTIVE, 
            NiveauGravite.CRITIQUE
        );
    }

    /**
     * Obtenir les statistiques des alertes
     */
    public Map<String, Object> getStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total alertes
        stats.put("totalAlertes", alerteRepository.count());
        
        // Alertes par statut
        stats.put("alertesActives", alerteRepository.countByStatut(StatutAlerte.ACTIVE));
        stats.put("alertesResolues", alerteRepository.countByStatut(StatutAlerte.RESOLUE));
        
        // Alertes critiques
        stats.put("alertesCritiques", alerteRepository.countAlertesCritiquesActives());
        
        // Statistiques par type
        Map<String, Long> parType = new HashMap<>();
        alerteRepository.countByType().forEach(row -> {
            parType.put(((TypeAlerte) row[0]).name(), (Long) row[1]);
        });
        stats.put("alertesParType", parType);
        
        // Statistiques par gravité
        Map<String, Long> parGravite = new HashMap<>();
        alerteRepository.countByGravite().forEach(row -> {
            parGravite.put(((NiveauGravite) row[0]).name(), (Long) row[1]);
        });
        stats.put("alertesParGravite", parGravite);
        
        return stats;
    }
}
