package com.coworking.orchestrator.dto;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReservationRestDTO {
    private Long clientId;
    private LocalDateTime debut;
    private LocalDateTime fin;
    private Double montantTotal; // Sera recalculé par le service REST
}