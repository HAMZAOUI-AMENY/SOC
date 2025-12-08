package com.coworking.graphql.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class StatistiqueGlobale {
    private Integer totalReservations;
    private Integer totalClients;
    private Integer totalEspaces;
    private Double tauxOccupation;
    private Double revenuTotal;
    private EspacePopulaire espacePopulaire;
    private ClientFidele clientFidele;
}