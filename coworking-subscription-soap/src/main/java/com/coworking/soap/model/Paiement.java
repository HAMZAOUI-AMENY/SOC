package com.coworking.soap.model;

import java.io.Serializable;
import jakarta.xml.bind.annotation.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class Paiement implements Serializable {
    private Long id;
    private Long idFacture;
    private double montant;
    private String moyenPaiement;    // CB, VIREMENT, etc.
    private java.util.Date datePaiement;
    private String reference;        // Référence bancaire
    private String statut;           // VALIDE, EN_ATTENTE, REFUSE
    private String commentaire;
}