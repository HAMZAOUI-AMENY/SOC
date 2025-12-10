package com.coworking.rest.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor
public class DisponibiliteEspace {
    private Long espaceId;
    private String nomEspace;
    private String type;
    private LocalDateTime debut;
    private LocalDateTime fin;
    private boolean disponible;
    private String raison;           // Si non disponible: "RESERVE", "MAINTENANCE"
}