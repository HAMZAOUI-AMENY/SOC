package com.coworking.rest.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class StatistiquesEspace {
    private Long espaceId;
    private String nomEspace;
    private int nombreReservations;
    private double tauxOccupation;   // En pourcentage
    private double revenuTotal;
    private double revenuMoyen;
    private double noteAvis;         // Note moyenne des évaluations
    private int nombreAvis;
    private Long clientFidele;       // ID du client ayant le plus réservé cet espace
}