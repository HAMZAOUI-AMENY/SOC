// File: SynchronisationReservationInput.java
package com.coworking.graphql.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SynchronisationReservationInput {
    private Long clientId;
    private Long espaceId;
    private LocalDateTime debut;
    private LocalDateTime fin;
    private Double montantTotal;
    private String nomClient;
    private String prenomClient;
    private String nomEspace;
    private String typeEspace;
    private String statut;
}