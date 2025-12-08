package com.coworking.grpc.repository;

import com.coworking.grpc.model.Incident;
import com.coworking.grpc.model.PrioriteIncident;
import com.coworking.grpc.model.StatutIncident;
import com.coworking.grpc.model.TypeIncident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {
    
    // Recherche par statut
    List<Incident> findByStatut(StatutIncident statut);
    
    // Recherche par priorité
    List<Incident> findByPriorite(PrioriteIncident priorite);
    
    // Recherche par type
    List<Incident> findByType(TypeIncident type);
    
    // Incidents par espace
    List<Incident> findByEspaceIdOrderByDateCreationDesc(Long espaceId);
    
    // Incidents rapportés par un utilisateur
    List<Incident> findByRapporteParOrderByDateCreationDesc(Long rapportePar);
    
    // Incidents ouverts par priorité
    List<Incident> findByStatutAndPrioriteOrderByDateCreationDesc(
        StatutIncident statut, 
        PrioriteIncident priorite
    );
    
    // Compter par statut
    long countByStatut(StatutIncident statut);
    
    // Incidents urgents non résolus
    @Query("SELECT i FROM Incident i WHERE i.statut != 'RESOLU' AND i.statut != 'FERME' " +
           "AND i.priorite = 'URGENTE' ORDER BY i.dateCreation DESC")
    List<Incident> findIncidentsUrgentsOuverts();
    
    // Statistiques par type
    @Query("SELECT i.type, COUNT(i) FROM Incident i GROUP BY i.type")
    List<Object[]> countByType();
}