package com.coworking.graphql.service;

import com.coworking.graphql.dto.ClientFidele;
import com.coworking.graphql.dto.EspacePopulaire;
import com.coworking.graphql.dto.StatistiqueEspace;
import com.coworking.graphql.repository.AvisRepository;
import com.coworking.graphql.repository.HistoriqueReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private HistoriqueReservationRepository historiqueRepository;

    @Autowired
    private AvisRepository avisRepository;

    // --- INDICATEURS GLOBAUX ---

    public Double calculerTauxOccupation() {
        Long totalEspacesLong = historiqueRepository.countDistinctEspaceId();
        double totalEspaces = (totalEspacesLong != null) ? totalEspacesLong.doubleValue() : 0.0;

        if (totalEspaces == 0) return 0.0;

        // Simplification: On considère qu'une réservation = 1 unité d'occupation
        Long reservations = historiqueRepository.countTotalReservations();
        double nbRes = (reservations != null) ? reservations.doubleValue() : 0.0;
        
        // Logique arbitraire pour l'exemple (à affiner selon votre règle métier)
        // Disons qu'on vise 30 résas par espace par mois
        return (nbRes / (totalEspaces * 30.0)) * 100.0; 
    }

    public Double calculerRevenuTotal() {
        Double revenu = historiqueRepository.sumRevenuTotal();
        return (revenu != null) ? revenu : 0.0;
    }
    
    // --- TOP ELEMENTS ---

    public EspacePopulaire getEspaceLePlusPopulaire() {
        List<Object[]> results = historiqueRepository.findMostPopularEspace();
        if (results.isEmpty()) return null;

        Object[] row = results.get(0);
        // Mapping sécurisé
        Long id = ((Number) row[0]).longValue();
        String nom = (String) row[1];
        Integer count = ((Number) row[2]).intValue();

        return new EspacePopulaire(id, nom, count);
    }

    public ClientFidele getClientLePlusFidele() {
        List<Object[]> results = historiqueRepository.findMostActiveClient();
        if (results.isEmpty()) return null;

        Object[] row = results.get(0);
        // Mapping sécurisé
        Long id = ((Number) row[0]).longValue();
        String nom = (String) row[1] + " " + (String) row[2];
        Integer count = ((Number) row[3]).intValue();
        Double total = ((Number) row[4]).doubleValue();

        return new ClientFidele(id, nom, count, total);
    }

    // --- LISTE DETAILLEE ---

    public List<StatistiqueEspace> getTopEspaces(int limit) {
        // Cette méthode nécessitait la correction dans le Repository
        List<Object[]> data = historiqueRepository.findStatistiquesByEspace();

        return data.stream()
            .map(row -> {
                StatistiqueEspace stat = new StatistiqueEspace();
                stat.setEspaceId(((Number) row[0]).longValue());
                stat.setNomEspace((String) row[1]);
                stat.setTypeEspace((String) row[2]);
                stat.setNombreReservations(((Number) row[3]).intValue());
                
                Double revenu = (row[4] != null) ? ((Number) row[4]).doubleValue() : 0.0;
                stat.setRevenuGenere(revenu);

                // Appel croisé au Repository Avis
                Double noteMoyenne = avisRepository.findAverageNoteByEspaceId(stat.getEspaceId());
                stat.setNoteMoyenne(noteMoyenne != null ? noteMoyenne : 0.0);
                
                // Calcul fictif du taux par espace
                stat.setTauxOccupation(stat.getNombreReservations() / 30.0 * 100); 

                return stat;
            })
            // Tri par note moyenne décroissante, puis par nb de réservations
            .sorted((a, b) -> {
                int compareNote = Double.compare(b.getNoteMoyenne(), a.getNoteMoyenne());
                if (compareNote != 0) return compareNote;
                return Integer.compare(b.getNombreReservations(), a.getNombreReservations());
            })
            .limit(limit)
            .collect(Collectors.toList());
    }
}