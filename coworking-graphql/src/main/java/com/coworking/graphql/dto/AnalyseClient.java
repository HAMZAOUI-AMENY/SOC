package com.coworking.graphql.dto;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class AnalyseClient {
    private Long clientId;
    private String nomComplet;
    private Integer nombreReservations;
    private Double montantTotalDepense;
    private Integer dureeOccupationTotale;
    private String espacePreferee;
    private java.time.OffsetDateTime derniereDateReservation;
}
