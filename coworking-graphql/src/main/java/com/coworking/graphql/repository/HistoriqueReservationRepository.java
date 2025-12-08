package com.coworking.graphql.repository;

import com.coworking.graphql.model.HistoriqueReservation;
import com.coworking.graphql.model.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime; // 👈 CORRECTION
import java.util.List;

public interface HistoriqueReservationRepository extends JpaRepository<HistoriqueReservation, Long> {
    
    List<HistoriqueReservation> findByClientIdOrderByDateDebutDesc(Long clientId);
    List<HistoriqueReservation> findByEspaceIdOrderByDateDebutDesc(Long espaceId);
    List<HistoriqueReservation> findByClientIdAndEspaceId(Long clientId, Long espaceId);
    
    // Modification des types ici : LocalDateTime -> OffsetDateTime
    List<HistoriqueReservation> findByDateDebutBetween(OffsetDateTime debut, OffsetDateTime fin);
    
    @Query("SELECT h FROM HistoriqueReservation h WHERE " +
             "(:clientId IS NULL OR h.clientId = :clientId) AND " +
             "(:espaceId IS NULL OR h.espaceId = :espaceId) AND " +
             "(:dateDebut IS NULL OR h.dateDebut >= :dateDebut) AND " +
             "(:dateFin IS NULL OR h.dateFin <= :dateFin) AND " +
             "(:statut IS NULL OR h.statut = :statut)")
    List<HistoriqueReservation> searchHistorique(
        @Param("clientId") Long clientId,
        @Param("espaceId") Long espaceId,
        @Param("dateDebut") OffsetDateTime dateDebut, // 👈 CORRECTION
        @Param("dateFin") OffsetDateTime dateFin,     // 👈 CORRECTION
        @Param("statut") StatutReservation statut
    );
    
    @Query("SELECT COUNT(h) FROM HistoriqueReservation h")
    Long countTotalReservations();
    
    @Query("SELECT SUM(h.montantTotal) FROM HistoriqueReservation h WHERE h.statut != 'ANNULEE'")
    Double sumRevenuTotal();
    
    @Query("SELECT COUNT(DISTINCT h.clientId) FROM HistoriqueReservation h")
    Long countDistinctClientId();

    @Query("SELECT COUNT(DISTINCT h.espaceId) FROM HistoriqueReservation h")
    Long countDistinctEspaceId();
    
    @Query("SELECT h.espaceId, h.nomEspace, COUNT(h) as nbReservations " +
            "FROM HistoriqueReservation h " +
            "GROUP BY h.espaceId, h.nomEspace " +
            "ORDER BY nbReservations DESC")
    List<Object[]> findMostPopularEspace();
    
    @Query("SELECT h.clientId, h.nomClient, h.prenomClient, COUNT(h) as nbReservations, SUM(h.montantTotal) as total " +
            "FROM HistoriqueReservation h " +
            "GROUP BY h.clientId, h.nomClient, h.prenomClient " +
            "ORDER BY nbReservations DESC")
    List<Object[]> findMostActiveClient();
    
    @Query("SELECT h.espaceId, h.nomEspace, h.typeEspace, COUNT(h), SUM(h.montantTotal) " +
            "FROM HistoriqueReservation h " +
            "WHERE h.statut != 'ANNULEE' " +
            "GROUP BY h.espaceId, h.nomEspace, h.typeEspace")
    List<Object[]> findStatistiquesByEspace();
}