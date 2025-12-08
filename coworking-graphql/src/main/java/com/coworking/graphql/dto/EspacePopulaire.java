package com.coworking.graphql.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class EspacePopulaire {
    private Long espaceId;
    private String nomEspace;
    private Integer nombreReservations;
}
