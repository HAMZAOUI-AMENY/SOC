package com.coworking.rest.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class ReservationDetailleeDTO {
    private Long id;
    private Long clientId;
    private String nomClient;
    private String emailClient;
    private Long espaceId;
    private String nomEspace;
    private String typeEspace;
    private LocalDateTime debut;
    private LocalDateTime fin;
    private int dureeHeures;
    private Double montantTotal;
    private String statut;           // CONFIRMEE, ANNULEE, TERMINEE, EN_COURS
    private List<String> equipements; // Liste des équipements de l'espace
    private Double noteEspace;       // Note moyenne de l'espace
}
