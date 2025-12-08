package com.coworking.graphql.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor
public class CreneauDisponible {
    private Long espaceId;
    private String nomEspace;
    private String typeEspace;
    private Integer capacite;
    private Double prixHeure;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Integer dureeDisponible;  // en heures
}