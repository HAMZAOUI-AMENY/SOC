package com.coworking.rest.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Equipement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nom;              // Ex: "Projecteur HD", "Tableau Blanc"
    private String type;             // Ex: "ELECTRONIQUE", "MOBILIER", "RESEAU"
    private boolean disponible;      // Est-ce disponible ?
    private int quantite;            // Nombre d'unités disponibles
    private String description;
}
