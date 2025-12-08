package com.coworking.graphql.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.OffsetDateTime; // 👈 CORRECTION
import java.time.ZoneOffset;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String message;

    @Enumerated(EnumType.STRING)
    private TypeNotification type;
    
    @Enumerated(EnumType.STRING)
    private StatutNotification statut; 

    private Long clientId;
    private boolean lue;

    @Column(nullable = false)
    private OffsetDateTime dateCreation; // 👈 CORRECTION

    @PrePersist
    protected void onCreate() {
        // On stocke en UTC ou avec le fuseau du serveur
        dateCreation = OffsetDateTime.now(); 
        if (statut == null) statut = StatutNotification.NON_LUE;
    }
}