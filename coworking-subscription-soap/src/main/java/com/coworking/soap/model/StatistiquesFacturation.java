package com.coworking.soap.model;

import java.io.Serializable;
import jakarta.xml.bind.annotation.*;
import lombok.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class StatistiquesFacturation implements Serializable {
    private int nombreFacturesTotal;
    private int nombreFacturesPayees;
    private int nombreFacturesImpayees;
    private double montantTotalFacture;
    private double montantTotalEncaisse;
    private double montantTotalImpaye;
    private double tauxPaiement;     // Pourcentage de factures payées
    private double moyenneMontantFacture;
    private PlanAbonnement planPlusPopulaire;
}