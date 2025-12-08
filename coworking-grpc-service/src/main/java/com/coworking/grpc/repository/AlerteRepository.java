package com.coworking.grpc.repository;

import com.coworking.grpc.model.Alerte;
import com.coworking.grpc.model.NiveauGravite;
import com.coworking.grpc.model.StatutAlerte;
import com.coworking.grpc.model.TypeAlerte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlerteRepository extends JpaRepository<Alerte, Long> {
    
    // Recherche par statut
    List<Alerte> findByStatut(StatutAlerte statut);
    
    // Recherche par gravité
    List<Alerte> findByGravite(NiveauGravite gravite);
    
    // Recherche par type
    List<Alerte> findByType(TypeAlerte type);
    
    // Alertes actives par gravité minimale
    List<Alerte> findByStatutAndGraviteGreaterThanEqual(
        StatutAlerte statut, 
        NiveauGravite gravite
    );
    
    // Alertes par espace
    List<Alerte> findByEspaceIdOrderByDateCreationDesc(Long espaceId);
    
    // Alertes actives
    List<Alerte> findByStatutOrderByDateCreationDesc(StatutAlerte statut);
    
    // Compter les alertes par statut
    long countByStatut(StatutAlerte statut);
    
    // Compter les alertes critiques actives
    @Query("SELECT COUNT(a) FROM Alerte a WHERE a.statut = 'ACTIVE' AND a.gravite = 'CRITIQUE'")
    long countAlertesCritiquesActives();
    
    // Statistiques par type
    @Query("SELECT a.type, COUNT(a) FROM Alerte a GROUP BY a.type")
    List<Object[]> countByType();
    
    // Statistiques par gravité
    @Query("SELECT a.gravite, COUNT(a) FROM Alerte a GROUP BY a.gravite")
    List<Object[]> countByGravite();
}