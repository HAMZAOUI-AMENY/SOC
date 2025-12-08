package com.coworking.graphql.dto;

import lombok.Data;

@Data
public class AvisInput {
    private Long espaceId;
    private Long clientId;
    private Integer note;
    private String commentaire;
}
