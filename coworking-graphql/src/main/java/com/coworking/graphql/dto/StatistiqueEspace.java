package com.coworking.graphql.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class StatistiqueEspace {
    private Long espaceId;
    private String nomEspace;
    private String typeEspace;
    private Integer nombreReservations;
    private Double tauxOccupation;
    private Double revenuGenere;
    private Double noteMoyenne;
}