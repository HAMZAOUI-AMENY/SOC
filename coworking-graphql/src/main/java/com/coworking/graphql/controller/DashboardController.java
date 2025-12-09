package com.coworking.graphql.controller;

import com.coworking.graphql.dto.*;
import com.coworking.graphql.model.HistoriqueReservation;
import com.coworking.graphql.model.StatutReservation;
import com.coworking.graphql.repository.HistoriqueReservationRepository;
import com.coworking.graphql.service.AnalyticsService;
import com.coworking.graphql.service.HistoriqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    @Autowired
    private HistoriqueReservationRepository historiqueRepository;

    @Autowired
    private HistoriqueService historiqueService;

    @Autowired
    private AnalyticsService analyticsService;

    // ========== QUERIES : Statistiques ==========\

    @QueryMapping
    public StatistiqueGlobale statistiquesGlobales() {
        StatistiqueGlobale stats = new StatistiqueGlobale();
        
        Long totalRes = historiqueRepository.countTotalReservations();
        stats.setTotalReservations(totalRes != null ? totalRes.intValue() : 0);
        
        Long totalCli = historiqueRepository.countDistinctClientId();
        stats.setTotalClients(totalCli != null ? totalCli.intValue() : 0);
        
        Long totalEsp = historiqueRepository.countDistinctEspaceId();
        stats.setTotalEspaces(totalEsp != null ? totalEsp.intValue() : 0);

        // Appel aux méthodes sécurisées du service
        stats.setTauxOccupation(analyticsService.calculerTauxOccupation());
        stats.setRevenuTotal(analyticsService.calculerRevenuTotal());
        stats.setEspacePopulaire(analyticsService.getEspaceLePlusPopulaire());
        stats.setClientFidele(analyticsService.getClientLePlusFidele());
        
        return stats;
    }
    
    @QueryMapping
    public List<StatistiqueEspace> topEspaces() {
        return analyticsService.getTopEspaces(5);
    }
    
    @QueryMapping
    public List<HistoriqueReservation> historiqueRecent(@Argument int limit) {
        // On récupère tout et on limite en Java (ou créer une méthode Pageable dans le repo)
        return historiqueRepository.findAll().stream()
                .sorted((h1, h2) -> h2.getDateReservation().compareTo(h1.getDateReservation()))
                .limit(limit)
                .toList();
    }
    
    // ========== MUTATIONS (Déjà corrigées précédemment) ==========
    
    @MutationMapping
    public HistoriqueReservation synchroniserReservation(@Argument SynchronisationReservationInput input) {
        Map<String, Object> data = new HashMap<>();
        data.put("clientId", input.getClientId());
        data.put("espaceId", input.getEspaceId());
        
        if (input.getDebut() != null) {
            data.put("debut", input.getDebut().atOffset(ZoneOffset.UTC).toString());
        }
        if (input.getFin() != null) {
            data.put("fin", input.getFin().atOffset(ZoneOffset.UTC).toString());
        }

        data.put("montantTotal", input.getMontantTotal());
        data.put("nomClient", input.getNomClient());
        data.put("prenomClient", input.getPrenomClient());
        data.put("nomEspace", input.getNomEspace());
        data.put("typeEspace", input.getTypeEspace());
        data.put("statut", input.getStatut());

        return historiqueService.synchroniserReservation(data);
    }
    
    @MutationMapping
    public HistoriqueReservation archiverReservation(@Argument Long id) {
        return historiqueRepository.findById(id)
            .map(h -> {
                h.setStatut(StatutReservation.TERMINEE);
                return historiqueRepository.save(h);
            }).orElse(null);
    }
}