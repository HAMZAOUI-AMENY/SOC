package com.coworking.graphql.repository;

import com.coworking.graphql.model.Avis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AvisRepository extends JpaRepository<Avis, Long> {
    
    // Tous les avis d'un espace
    List<Avis> findByEspaceId(Long espaceId);
    
    // Tous les avis d'un client
    List<Avis> findByClientId(Long clientId);
    
    // Note moyenne d'un espace
    @Query("SELECT AVG(a.note) FROM Avis a WHERE a.espaceId = :espaceId")
    Double findAverageNoteByEspaceId(@Param("espaceId") Long espaceId);
    
    // Espaces les mieux notés
    @Query("SELECT a.espaceId, AVG(a.note) as moyenneNote, COUNT(a) as nbAvis " +
           "FROM Avis a " +
           "GROUP BY a.espaceId " +
           "HAVING COUNT(a) >= 3 " +
           "ORDER BY moyenneNote DESC")
    List<Object[]> findTopRatedEspaces();
    
    // Avis triés par date (plus récents en premier)
    List<Avis> findByEspaceIdOrderByDateAvisDesc(Long espaceId);
}