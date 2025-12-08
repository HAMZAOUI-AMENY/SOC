package com.coworking.graphql.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class ClientFidele {
    private Long clientId;
    private String nomComplet;
    private Integer nombreReservations;
    private Double montantTotal;
}