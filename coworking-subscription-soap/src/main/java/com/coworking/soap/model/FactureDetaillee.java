package com.coworking.soap.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class FactureDetaillee implements Serializable {
    private Long idFacture;
    private String numeroFacture;    // Ex: "FACT-2025-001"
    private Long idClient;
    private String nomClient;        // Enrichissement : nom du client
    private String emailClient;      // Pour envoi par email
    
    private List<LigneFacture> lignes = new ArrayList<>();
    
    private double sousTotal;        // Somme des montantHT
    private double montantTVA;       // Somme des montantTVA
    private double montantRemise;    // Remise appliquée
    private double montantTotal;     // sousTotal + montantTVA - montantRemise
    
    private boolean estPayee = false;
    private java.util.Date dateEmission;
    private java.util.Date dateEcheance;
    private java.util.Date datePaiement;
    
    private String statutPaiement;   // IMPAYEE, PAYEE, EN_RETARD
    private String moyenPaiement;    // CB, VIREMENT, CHEQUE, ESPECES
    private String notes;            // Notes additionnelles
}
