package com.coworking.graphql.service;

import com.coworking.graphql.model.Avis;
import com.coworking.graphql.model.HistoriqueReservation;
import com.coworking.graphql.repository.AvisRepository;
import com.coworking.graphql.repository.HistoriqueReservationRepository; // NOUVEAU

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
// SUPPRESSION : import org.springframework.web.client.RestTemplate;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.Optional;
// SUPPRESSION : import java.util.Map; // plus nécessaire

@Service
public class AvisService {

    @Autowired
    private AvisRepository avisRepository;
    
    // NOUVEAU : Injection du Repository pour récupérer les noms
    @Autowired
    private HistoriqueReservationRepository historiqueRepository; 
    
    // SUPPRESSION : @Autowired private RestTemplate restTemplate;
    
    private final Sinks.Many<Avis> avisSink = 
        Sinks.many().multicast().onBackpressureBuffer();
    
    // SUPPRESSION : private static final String REST_SERVICE_URL = "http://localhost:8082/api/v1";

    /**
     * Ajouter un avis avec enrichissement des données à partir de l'historique local.
     */
    public Avis ajouterAvisComplet(Long espaceId, Long clientId, Integer note, String commentaire) {
        // Validation
        if (note < 1 || note > 5) {
            throw new IllegalArgumentException("La note doit être entre 1 et 5");
        }
        
        Avis avis = new Avis();
        avis.setEspaceId(espaceId);
        avis.setClientId(clientId);
        avis.setNote(note);
        avis.setCommentaire(commentaire);
        
        // CORRECTION : Enrichir avec les noms depuis l'historique local
        enrichirAvecNoms(avis);
        
        Avis saved = avisRepository.save(avis);
        
        // Émettre vers les abonnés
        avisSink.tryEmitNext(saved);
        
        return saved;
    }
    
    /**
     * CORRECTION : Enrichir un avis avec les noms depuis l'historique de réservation local.
     */
    private void enrichirAvecNoms(Avis avis) {
        // 1. Récupérer le nom de l'espace (via la dernière réservation de cet espace)
        historiqueRepository.findByEspaceIdOrderByDateDebutDesc(avis.getEspaceId())
            .stream()
            .findFirst()
            .ifPresent(h -> avis.setNomEspace(h.getNomEspace()));
            
        // 2. Récupérer le nom du client (via la dernière réservation de ce client)
        historiqueRepository.findByClientIdOrderByDateDebutDesc(avis.getClientId())
            .stream()
            .findFirst()
            .ifPresent(h -> avis.setNomClient(h.getNomClient() + " " + h.getPrenomClient()));
    }
    
    /**
     * Calculer la note moyenne d'un espace
     */
    public Double getNoteMoyenne(Long espaceId) {
        Double moyenne = avisRepository.findAverageNoteByEspaceId(espaceId);
        return moyenne != null ? moyenne : 0.0;
    }
    
    /**
     * CORRECTION : Vérifier si un client peut laisser un avis (a déjà réservé l'espace)
     */
    public boolean peutLaisserAvis(Long clientId, Long espaceId) {
        // La méthode findByClientIdAndEspaceId doit être ajoutée au Repository.
        Optional<HistoriqueReservation> reservation = 
            historiqueRepository.findByClientIdAndEspaceId(clientId, espaceId).stream().findAny();
            
        return reservation.isPresent();
    }
    
    /**
     * Obtenir les avis récents d'un espace
     */
    public List<Avis> getAvisRecents(Long espaceId, int limit) {
        return avisRepository.findByEspaceIdOrderByDateAvisDesc(espaceId)
            .stream()
            .limit(limit)
            .toList();
    }
    
    /**
     * Obtenir le Sink pour les subscriptions
     */
    public Sinks.Many<Avis> getAvisSink() {
        return avisSink;
    }
}