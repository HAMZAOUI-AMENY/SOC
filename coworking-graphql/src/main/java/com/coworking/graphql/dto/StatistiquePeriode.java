package com.coworking.graphql.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class StatistiquePeriode {
    private String periode;
    private Integer nombreReservations;
    private Double revenu;
    private Double tauxOccupation;
}