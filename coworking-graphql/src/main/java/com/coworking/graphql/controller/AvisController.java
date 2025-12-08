package com.coworking.graphql.controller;

import com.coworking.graphql.model.Avis;
import com.coworking.graphql.repository.AvisRepository;
import com.coworking.graphql.dto.AvisInput;
import com.coworking.graphql.service.AvisService; // NOUVEAU

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.List;

@Controller
public class AvisController {

    @Autowired
    private AvisRepository avisRepository;
    
    @Autowired
    private AvisService avisService; // NOUVEAU : Injection du service
    
    private final Sinks.Many<Avis> avisSink = 
        Sinks.many().multicast().onBackpressureBuffer();

    // ========== QUERIES (Utilisent toujours le Repository) ==========
    
    @QueryMapping
    public List<Avis> avisByEspace(@Argument Long espaceId) {
        return avisRepository.findByEspaceIdOrderByDateAvisDesc(espaceId);
    }
    
    @QueryMapping
    public List<Avis> avisByClient(@Argument Long clientId) {
        return avisRepository.findByClientId(clientId);
    }
    
    @QueryMapping
    public Double noteMoyenneEspace(@Argument Long espaceId) {
        Double moyenne = avisRepository.findAverageNoteByEspaceId(espaceId);
        return moyenne != null ? moyenne : 0.0;
    }

    // ========== MUTATIONS ==========
    
    @MutationMapping
    public Avis ajouterAvis(@Argument AvisInput input) {
        // CORRECTION : Délégation complète au AvisService.ajouterAvisComplet
        // Le service gère la validation, l'enrichissement local des noms 
        // (via HistoriqueReservationRepository) et l'enregistrement.
        return avisService.ajouterAvisComplet(
            input.getEspaceId(), 
            input.getClientId(), 
            input.getNote(), 
            input.getCommentaire()
        );
    }
    
    @MutationMapping
    public Avis modifierAvis(@Argument Long id, @Argument AvisInput input) {
        return avisRepository.findById(id)
            .map(avis -> {
                if (input.getNote() >= 1 && input.getNote() <= 5) {
                    avis.setNote(input.getNote());
                }
                avis.setCommentaire(input.getCommentaire());
                return avisRepository.save(avis);
            })
            .orElse(null);
    }
    
    @MutationMapping
    public Boolean supprimerAvis(@Argument Long id) {
        try {
            avisRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ========== SUBSCRIPTIONS ==========
    
    @SubscriptionMapping
    public Flux<Avis> nouvelAvis(@Argument Long espaceId) {
        return avisSink.asFlux()
            .filter(avis -> avis.getEspaceId().equals(espaceId));
    }
}