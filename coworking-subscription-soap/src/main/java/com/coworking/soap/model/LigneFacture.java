package com.coworking.soap.model;

import java.io.Serializable;
import jakarta.xml.bind.annotation.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class LigneFacture implements Serializable {
    private Long id;
    private String designation;      // Ex: "Abonnement Flex 5 Jours - Janvier 2025"
    private int quantite;            // Ex: 1
    private double prixUnitaire;     // Ex: 100.0
    private double montantHT;        // quantite * prixUnitaire
    private double tauxTVA;          // Ex: 0.20 (20%)
    private double montantTVA;       // montantHT * tauxTVA
    private double montantTTC;       // montantHT + montantTVA
}