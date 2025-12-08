package com.coworking.graphql.service;

import com.coworking.graphql.dto.PeriodeStatistique;
import com.coworking.graphql.dto.StatistiqueEspace;
import com.coworking.graphql.dto.StatistiquePeriode;
import com.coworking.graphql.model.HistoriqueReservation;
import com.coworking.graphql.model.StatutReservation;
import com.coworking.graphql.repository.AvisRepository;
import com.coworking.graphql.repository.HistoriqueReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private HistoriqueReservationRepository historiqueRepository;

    @Autowired
    private AvisRepository avisRepository;

    // ========== MÉTHODES DE STATISTIQUES ==========

    /**
     * Calculer le taux d'occupation global
     */
    public Double calculerTauxOccupation() {
        Long totalEspacesLong = historiqueRepository.countDistinctEspaceId();
        Integer totalEspaces = totalEspacesLong != null ? totalEspacesLong.intValue() : 0;

        if (totalEspaces == 0) {
            return 0.0;
        }

        long reservationsActives = historiqueRepository.findAll().stream()
            .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE || 
                         r.getStatut() == StatutReservation.EN_COURS)
            .count();

        return (double) reservationsActives / totalEspaces * 100;
    }

    /**
     * Obtenir les statistiques par période
     */
    public List<StatistiquePeriode> getStatistiquesPeriode(
        PeriodeStatistique periode, 
        int annee, 
        Integer mois
    ) {
        List<HistoriqueReservation> reservations;

        if (mois != null) {
            LocalDateTime debut = LocalDateTime.of(annee, mois, 1, 0, 0);
            LocalDateTime fin = debut.plusMonths(1).minusSeconds(1);
            // Attention : Assurez-vous que votre Repository accepte LocalDateTime, 
            // sinon une conversion vers OffsetDateTime sera nécessaire ici aussi.
            reservations = historiqueRepository.findByDateDebutBetween(debut, fin);
        } else {
            LocalDateTime debut = LocalDateTime.of(annee, 1, 1, 0, 0);
            LocalDateTime fin = LocalDateTime.of(annee, 12, 31, 23, 59);
            reservations = historiqueRepository.findByDateDebutBetween(debut, fin);
        }

        // Grouper par période
        Map<String, List<HistoriqueReservation>> groupes = switch (periode) {
            case JOUR -> reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getDateDebut().toLocalDate().toString()));
            case SEMAINE -> reservations.stream()
                .collect(Collectors.groupingBy(r -> "Semaine " + r.getDateDebut().getDayOfYear() / 7));
            case MOIS -> reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getDateDebut().getMonth().toString()));
            case ANNEE -> reservations.stream()
                .collect(Collectors.groupingBy(r -> String.valueOf(r.getDateDebut().getYear())));
        };

        return groupes.entrySet().stream()
            .map(entry -> {
                StatistiquePeriode stat = new StatistiquePeriode();
                stat.setPeriode(entry.getKey());
                stat.setNombreReservations(entry.getValue().size());

                double revenu = entry.getValue().stream()
                    .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                    .mapToDouble(HistoriqueReservation::getMontantTotal)
                    .sum();
                stat.setRevenu(revenu);

                // TODO: Implémenter le calcul réel du taux d'occupation par période
                stat.setTauxOccupation(50.0); 

                return stat;
            })
            .collect(Collectors.toList());
    }

    /**
     * Recommandations personnalisées pour un client
     */
    public List<StatistiqueEspace> recommanderEspaces(Long clientId) {
        List<HistoriqueReservation> historique = 
            historiqueRepository.findByClientIdOrderByDateDebutDesc(clientId);

        if (historique.isEmpty()) {
            return getTopEspaces(5);
        }

        Map<String, Long> typesPreferences = historique.stream()
            .collect(Collectors.groupingBy(
                HistoriqueReservation::getTypeEspace, 
                Collectors.counting()
            ));

        String typePreferee = typesPreferences.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);

        List<Object[]> data = historiqueRepository.findStatistiquesByEspace();

        return data.stream()
            .filter(row -> typePreferee == null || typePreferee.equals(row[2]))
            .map(row -> {
                StatistiqueEspace stat = new StatistiqueEspace();
                stat.setEspaceId((Long) row[0]);
                stat.setNomEspace((String) row[1]);
                stat.setTypeEspace((String) row[2]);
                stat.setNombreReservations(((Long) row[3]).intValue());
                stat.setRevenuGenere((Double) row[4]);

                Double noteMoyenne = avisRepository.findAverageNoteByEspaceId((Long) row[0]);
                stat.setNoteMoyenne(noteMoyenne);

                return stat;
            })
            .sorted((a, b) -> {
                double scoreA = (a.getNoteMoyenne() != null ? a.getNoteMoyenne() : 0) * 0.7 +
                                a.getNombreReservations() * 0.3;
                double scoreB = (b.getNoteMoyenne() != null ? b.getNoteMoyenne() : 0) * 0.7 +
                                b.getNombreReservations() * 0.3;
                return Double.compare(scoreB, scoreA);
            })
            .limit(5)
            .collect(Collectors.toList());
    }

    /**
     * Top espaces les mieux notés
     */
    public List<StatistiqueEspace> getTopEspaces(int limit) {
        List<Object[]> data = historiqueRepository.findStatistiquesByEspace();

        return data.stream()
            .map(row -> {
                StatistiqueEspace stat = new StatistiqueEspace();
                stat.setEspaceId((Long) row[0]);
                stat.setNomEspace((String) row[1]);
                stat.setTypeEspace((String) row[2]);
                stat.setNombreReservations(((Long) row[3]).intValue());
                stat.setRevenuGenere((Double) row[4]);

                Double noteMoyenne = avisRepository.findAverageNoteByEspaceId((Long) row[0]);
                stat.setNoteMoyenne(noteMoyenne);

                return stat;
            })
            .filter(s -> s.getNoteMoyenne() != null)
            .sorted((a, b) -> Double.compare(
                b.getNoteMoyenne() != null ? b.getNoteMoyenne() : 0,
                a.getNoteMoyenne() != null ? a.getNoteMoyenne() : 0
            ))
            .limit(limit)
            .collect(Collectors.toList());
    }
}