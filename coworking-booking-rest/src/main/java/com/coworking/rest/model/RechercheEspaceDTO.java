package com.coworking.rest.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RechercheEspaceDTO {
    private String type;             // Filtrer par type
    private Integer capaciteMin;
    private Integer capaciteMax;
    private Double prixMin;
    private Double prixMax;
    private LocalDateTime dateDebut; // Disponibilité requise
    private LocalDateTime dateFin;
    private Double noteMin;          // Note minimale
    private List<String> equipementsRequis; // Équipements obligatoires
    private String triPar;           // "prix", "capacite", "note"
    private String ordre;            // "asc", "desc"
}