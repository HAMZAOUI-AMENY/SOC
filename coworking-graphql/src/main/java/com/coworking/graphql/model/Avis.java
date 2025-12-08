package com.coworking.graphql.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.OffsetDateTime; // 👈 CORRECTION

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Avis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long espaceId;
    private Long clientId;
    
    @Column(nullable = false)
    private Integer note;
    
    @Column(length = 1000)
    private String commentaire;
    
    private OffsetDateTime dateAvis; // 👈 CORRECTION
    
    private String nomEspace;
    private String nomClient;
    
    @PrePersist
    protected void onCreate() {
        dateAvis = OffsetDateTime.now();
    }
}