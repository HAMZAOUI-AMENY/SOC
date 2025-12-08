package com.coworking.graphql.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.OffsetDateTime; // 👈 CORRECTION
import java.time.temporal.ChronoUnit;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class HistoriqueReservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long clientId;
    private Long espaceId;
    
    // Dates avec Fuseau Horaire pour GraphQL
    private OffsetDateTime dateDebut; 
    private OffsetDateTime dateFin;
    private OffsetDateTime dateReservation;
    
    private Double montantTotal;
    
    @Enumerated(EnumType.STRING)
    private StatutReservation statut;
    
    private String nomClient;
    private String prenomClient;
    private String nomEspace;
    private String typeEspace;
    
    public Integer getDureeHeures() {
        if (dateDebut != null && dateFin != null) {
            return (int) ChronoUnit.HOURS.between(dateDebut, dateFin);
        }
        return 0;
    }
    
    @PrePersist
    protected void onCreate() {
        if (dateReservation == null) {
            dateReservation = OffsetDateTime.now();
        }
        if (statut == null) {
            statut = StatutReservation.CONFIRMEE;
        }
    }
}