package com.coworking.grpc.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "alertes")
@Data @NoArgsConstructor @AllArgsConstructor
public class Alerte {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(length = 1000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeAlerte type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NiveauGravite gravite;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAlerte statut;
    
    private Long espaceId;  // Référence logique (pas de FK pour rester indépendant)
    private String nomEspace;
    
    @Column(nullable = false)
    private LocalDateTime dateCreation;
    
    private LocalDateTime dateResolution;
    
    @Column(length = 2000)
    private String commentaireResolution;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (statut == null) {
            statut = StatutAlerte.ACTIVE;
        }
    }
}
