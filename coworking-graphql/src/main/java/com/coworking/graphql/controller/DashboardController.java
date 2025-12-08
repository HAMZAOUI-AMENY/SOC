package com.coworking.graphql.controller;

import com.coworking.graphql.dto.*;
import com.coworking.graphql.model.ClientFidele;
import com.coworking.graphql.model.EspacePopulaire;
import com.coworking.graphql.model.HistoriqueReservation;
import com.coworking.graphql.model.StatutReservation;
import com.coworking.graphql.repository.AvisRepository;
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
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    @Autowired
    private HistoriqueReservationRepository historiqueRepository;

    @Autowired
    private AvisRepository avisRepository;

    @Autowired
    private HistoriqueService historiqueService;

    @Autowired
    private AnalyticsService analyticsService;

    // ========== QUERIES : Statistiques ==========

    @QueryMapping
    public StatistiqueGlobale statistiquesGlobales() {
        StatistiqueGlobale stats = new StatistiqueGlobale();

        // Total réservations
        Long totalRes = historiqueRepository.countTotalReservations();
        stats.setTotalReservations(totalRes != null ? totalRes.intValue() : 0);

        // Revenu total
        Double revenu = historiqueRepository.sumRevenuTotal();
        stats.setRevenuTotal(revenu != null ? revenu : 0.0);

        // Taux d'occupation
        stats.setTauxOccupation(analyticsService.calculerTauxOccupation());

        // Calcul local du total clients
        Long totalClients = historiqueRepository.countDistinctClientId();
        stats.setTotalClients(totalClients != null ? totalClients.intValue() : 0);

        // Calcul local du total espaces
        Long totalEspaces = historiqueRepository.countDistinctEspaceId();
        stats.setTotalEspaces(totalEspaces != null ? totalEspaces.intValue() : 0);

        // Espace populaire
        List<Object[]> espacePopData = historiqueRepository.findMostPopularEspace();
        if (!espacePopData.isEmpty()) {
            Object[] data = espacePopData.get(0);
            EspacePopulaire espacePop = new EspacePopulaire();
            espacePop.setEspaceId((Long) data[0]);
            espacePop.setNomEspace((String) data[1]);
            espacePop.setNombreReservations(((Long) data[2]).intValue());
            stats.setEspacePopulaire(espacePop);
        }

        // Client fidèle
        List<Object[]> clientData = historiqueRepository.findMostActiveClient();
        if (!clientData.isEmpty()) {
            Object[] data = clientData.get(0);
            ClientFidele client = new ClientFidele();
            client.setClientId((Long) data[0]);
            String nom = (String) data[1];
            String prenom = (String) data[2];
            client.setNomComplet(nom + " " + prenom);
            client.setNombreReservations(((Long) data[3]).intValue());
            client.setMontantTotal((Double) data[4]);
            stats.setClientFidele(client);
        }

        return stats;
    }

    @QueryMapping
    public List<StatistiquePeriode> statistiquesByPeriode(
            @Argument PeriodeStatistique periode,
            @Argument int annee,
            @Argument Integer mois
    ) {
        return analyticsService.getStatistiquesPeriode(periode, annee, mois);
    }

    @QueryMapping
    public List<StatistiqueEspace> statistiquesEspaces() {
        List<Object[]> data = historiqueRepository.findStatistiquesByEspace();

        return data.stream().map(row -> {
            StatistiqueEspace stat = new StatistiqueEspace();
            stat.setEspaceId((Long) row[0]);
            stat.setNomEspace((String) row[1]);
            stat.setTypeEspace((String) row[2]);
            stat.setNombreReservations(((Long) row[3]).intValue());
            stat.setRevenuGenere((Double) row[4]);

            // Ajouter la note moyenne
            Double noteMoyenne = avisRepository.findAverageNoteByEspaceId((Long) row[0]);
            stat.setNoteMoyenne(noteMoyenne);

            stat.setTauxOccupation(0.0);

            return stat;
        }).toList();
    }

    @QueryMapping
    public AnalyseClient analyseClient(@Argument Long clientId) {
        AnalyseClient analyse = new AnalyseClient();
        analyse.setClientId(clientId);

        // Initialisation par défaut
        analyse.setNomComplet("Client " + clientId + " (N/A)");
        analyse.setNombreReservations(0);
        analyse.setMontantTotalDepense(0.0);
        analyse.setDureeOccupationTotale(0);

        List<HistoriqueReservation> reservations =
                historiqueRepository.findByClientIdOrderByDateDebutDesc(clientId);

        if (!reservations.isEmpty()) {
            HistoriqueReservation derniere = reservations.get(0);

            analyse.setNomComplet(derniere.getNomClient() + " " + derniere.getPrenomClient());

            // ✅ CORRECTION : Derniere date est déjà un OffsetDateTime dans l'entité
            analyse.setDerniereDateReservation(derniere.getDateDebut());

            analyse.setNombreReservations(reservations.size());

            double totalDepense = reservations.stream()
                    .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                    .mapToDouble(HistoriqueReservation::getMontantTotal)
                    .sum();
            analyse.setMontantTotalDepense(totalDepense);

            int totalHeures = reservations.stream()
                    .mapToInt(HistoriqueReservation::getDureeHeures)
                    .sum();
            analyse.setDureeOccupationTotale(totalHeures);

            String espacePreferee = reservations.stream()
                    .collect(Collectors.groupingBy(
                            HistoriqueReservation::getNomEspace,
                            Collectors.counting()
                    ))
                    .entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
            analyse.setEspacePreferee(espacePreferee);
        }

        return analyse;
    }

    @QueryMapping
    public List<StatistiqueEspace> topEspaces(@Argument Integer limit) {
        return analyticsService.getTopEspaces(limit != null ? limit : 5);
    }

    @QueryMapping
    public List<StatistiqueEspace> recommandationsEspaces(@Argument Long clientId) {
        return analyticsService.recommanderEspaces(clientId);
    }

    // ========== QUERIES : Historique ==========

    @QueryMapping
    public List<HistoriqueReservation> historiqueReservations() {
        return historiqueRepository.findAll();
    }

    @QueryMapping
    public List<HistoriqueReservation> searchHistorique(@Argument RechercheHistoriqueInput criteres) {
        StatutReservation statut = null;
        if (criteres.getStatut() != null) {
            statut = StatutReservation.valueOf(criteres.getStatut());
        }

        return historiqueRepository.searchHistorique(
                criteres.getClientId(),
                criteres.getEspaceId(),
                criteres.getDateDebut(),
                criteres.getDateFin(),
                statut
        );
    }

    @QueryMapping
    public List<HistoriqueReservation> historiqueByClient(@Argument Long clientId) {
        return historiqueRepository.findByClientIdOrderByDateDebutDesc(clientId);
    }

    @QueryMapping
    public List<HistoriqueReservation> historiqueByEspace(@Argument Long espaceId) {
        return historiqueRepository.findByEspaceIdOrderByDateDebutDesc(espaceId);
    }

    // ========== MUTATIONS ==========

    @MutationMapping
    public HistoriqueReservation archiverReservation(@Argument Long id) {
        return historiqueRepository.findById(id)
                .map(reservation -> {
                    reservation.setStatut(StatutReservation.TERMINEE);
                    return historiqueRepository.save(reservation);
                })
                .orElse(null);
    }

    @MutationMapping
    public HistoriqueReservation synchroniserReservation(@Argument SynchronisationReservationInput input) {

        Map<String, Object> data = new HashMap<>();
        data.put("clientId", input.getClientId());
        data.put("espaceId", input.getEspaceId());

        // ✅ CORRECTION CRITIQUE : Conversion LocalDateTime -> OffsetDateTime (UTC) -> String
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
}