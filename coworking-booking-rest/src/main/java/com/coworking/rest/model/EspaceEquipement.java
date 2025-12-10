package com.coworking.rest.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class EspaceEquipement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Espace espace;
    
    @ManyToOne
    private Equipement equipement;
    
    private int quantite;            // Nombre d'unités de cet équipement dans l'espace
}