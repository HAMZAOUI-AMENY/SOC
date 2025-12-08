package com.coworking.grpc.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "incidents")
@Data @NoArgsConstructor @AllArgsConstructor
public class Incident {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(length = 2000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeIncident type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioriteIncident priorite;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutIncident statut;
    
    private Long espaceId;      // Référence logique
    private Long rapportePar;   // ID du client/employé (référence logique)
    
    @Column(nullable = false)
    private LocalDateTime dateCreation;
    
    private LocalDateTime dateResolution;
    
    @Column(length = 2000)
    private String commentaireResolution;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (statut == null) {
            statut = StatutIncident.OUVERT;
        }
    }
}