package com.coworking.rest.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Espace {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom; // Ex: Salle Alpha, Bureau B201
    private String type; // Ex: "SALLE_REUNION", "BUREAU_PRIVE"
    private int capacite;
    private double prixHeure;
}