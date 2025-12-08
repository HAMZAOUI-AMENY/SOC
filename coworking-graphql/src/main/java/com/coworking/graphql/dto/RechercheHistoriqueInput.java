package com.coworking.graphql.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RechercheHistoriqueInput {
    private Long clientId;
    private Long espaceId;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String statut;
}