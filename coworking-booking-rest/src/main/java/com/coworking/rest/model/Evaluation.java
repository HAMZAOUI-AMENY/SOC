package com.coworking.rest.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Evaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Espace espace;
    
    private Long clientId;
    private int note;                // Entre 1 et 5
    private String commentaire;
    private LocalDateTime dateEvaluation;
    
    // Critères détaillés
    private Integer notePropreté;    // 1-5
    private Integer noteConfort;     // 1-5
    private Integer noteEquipement;  // 1-5
    private Integer noteEmplacement; // 1-5
}
