// File: AnalyseClient.java (corrigé)

package com.coworking.graphql.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
// import java.time.LocalDateTime; 👈 À supprimer
import java.time.OffsetDateTime; // 👈 NOUVEL IMPORT

@Data @NoArgsConstructor @AllArgsConstructor
public class AnalyseClient {
    private Long clientId;
    private String nomComplet;
    private Integer nombreReservations;
    private Double montantTotalDepense;
    private Integer dureeOccupationTotale;  // en heures
    private String espacePreferee;
    
    // CORRIGÉ : Utiliser OffsetDateTime pour correspondre au type GraphQL DateTime
    private OffsetDateTime derniereDateReservation; 
}