package com.coworking.rest.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class StatistiquesClient {
    private Long clientId;
    private String nomComplet;
    private int nombreReservations;
    private double montantTotalDepense;
    private int heuresReservees;
    private String espacePreferé;    // Nom de l'espace le plus réservé
    private double noteMoyenneDonnee; // Note moyenne donnée par le client
}