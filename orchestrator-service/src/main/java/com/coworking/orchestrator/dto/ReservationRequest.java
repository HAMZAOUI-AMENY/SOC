package com.coworking.orchestrator.dto;
import lombok.Data;

@Data
public class ReservationRequest {
    private Long clientId;
    private Long espaceId;
    private String dateDebut; // Format texte "2023-12-01T10:00"
    private String dateFin;
}