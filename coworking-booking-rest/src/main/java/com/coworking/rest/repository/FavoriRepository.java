package com.coworking.rest.repository;

import com.coworking.rest.model.Favori;
import com.coworking.rest.model.Espace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FavoriRepository extends JpaRepository<Favori, Long> {
    List<Favori> findByClientId(Long clientId);
    
    @Query("SELECT f FROM Favori f WHERE f.clientId = :clientId AND f.espace.id = :espaceId")
    Optional<Favori> findByClientIdAndEspaceId(
        @Param("clientId") Long clientId, 
        @Param("espaceId") Long espaceId
    );
    
    boolean existsByClientIdAndEspace(Long clientId, Espace espace);
}