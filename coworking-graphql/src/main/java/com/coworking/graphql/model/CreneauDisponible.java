package com.coworking.graphql.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.OffsetDateTime;

@Data @NoArgsConstructor @AllArgsConstructor
public class CreneauDisponible {
    private Long espaceId;
    private String nomEspace;
    private String typeEspace;
    private Integer capacite;
    private Double prixHeure;
    private OffsetDateTime dateDebut;
    private OffsetDateTime dateFin;
    private Integer dureeDisponible;  // en heures
}