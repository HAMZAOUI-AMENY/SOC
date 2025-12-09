package com.coworking.orchestrator.dto;

import lombok.Data;

@Data
public class IncidentRequest {
    private Long clientId;
    private Long espaceId;
    private String titre;
    private String description;
    private String type;        // TECHNIQUE, SECURITE, HYGIENE, EQUIPEMENT, RESEAU, CLIMATISATION
    private String priorite;    // BASSE, MOYENNE, HAUTE, URGENTE
}