package com.coworking.graphql.repository;

import com.coworking.graphql.model.HistoriqueReservation;
import com.coworking.graphql.model.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.List;

public interface HistoriqueReservationRepository extends JpaRepository<HistoriqueReservation, Long> {
    
    List<HistoriqueReservation> findByClientIdOrderByDateDebutDesc(Long clientId);
    List<HistoriqueReservation> findByEspaceIdOrderByDateDebutDesc(Long espaceId);
    List<HistoriqueReservation> findByClientIdAndEspaceId(Long clientId, Long espaceId);
    
    // Recherche multicritères
    @Query("SELECT h FROM HistoriqueReservation h WHERE " +
             "(:clientId IS NULL OR h.clientId = :clientId) AND " +
             "(:espaceId IS NULL OR h.espaceId = :espaceId) AND " +
             "(:dateDebut IS NULL OR h.dateDebut >= :dateDebut) AND " +
             "(:dateFin IS NULL OR h.dateFin <= :dateFin) AND " +
             "(:statut IS NULL OR h.statut = :statut)")
    List<HistoriqueReservation> searchHistorique(
            @Param("clientId") Long clientId,
            @Param("espaceId") Long espaceId,
            @Param("dateDebut") OffsetDateTime dateDebut,
            @Param("dateFin") OffsetDateTime dateFin,
            @Param("statut") StatutReservation statut
    );
    
    // --- STATISTIQUES ---

    @Query("SELECT COUNT(h) FROM HistoriqueReservation h")
    Long countTotalReservations();
    
    @Query("SELECT SUM(h.montantTotal) FROM HistoriqueReservation h WHERE h.statut != 'ANNULEE'")
    Double sumRevenuTotal();
    
    @Query("SELECT COUNT(DISTINCT h.clientId) FROM HistoriqueReservation h")
    Long countDistinctClientId();

    @Query("SELECT COUNT(DISTINCT h.espaceId) FROM HistoriqueReservation h")
    Long countDistinctEspaceId();
    
    // Espace le plus populaire (pour StatistiqueGlobale)
    // Retourne: [espaceId, nomEspace, nbReservations]
    @Query("SELECT h.espaceId, h.nomEspace, COUNT(h) as nb " +
            "FROM HistoriqueReservation h " +
            "GROUP BY h.espaceId, h.nomEspace " +
            "ORDER BY nb DESC")
    List<Object[]> findMostPopularEspace();
    
    // Client le plus actif (pour StatistiqueGlobale)
    // Retourne: [clientId, nomClient, prenomClient, nbReservations, totalDepense]
    @Query("SELECT h.clientId, h.nomClient, h.prenomClient, COUNT(h) as nb, SUM(h.montantTotal) as total " +
            "FROM HistoriqueReservation h " +
            "GROUP BY h.clientId, h.nomClient, h.prenomClient " +
            "ORDER BY nb DESC")
    List<Object[]> findMostActiveClient();
    
    // Statistiques par Espace (pour le tableau de bord détaillé)
    // Retourne: [espaceId, nomEspace, typeEspace, count, sum]
    @Query("SELECT h.espaceId, h.nomEspace, h.typeEspace, COUNT(h), SUM(h.montantTotal) " +
           "FROM HistoriqueReservation h " +
           "GROUP BY h.espaceId, h.nomEspace, h.typeEspace")
    List<Object[]> findStatistiquesByEspace();
}