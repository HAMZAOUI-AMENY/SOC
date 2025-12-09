package com.coworking.soap.model;

import java.io.Serializable;
import jakarta.xml.bind.annotation.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class Remise implements Serializable {
    private Long id;
    private String code;             // Ex: "BIENVENUE10"
    private String type;             // POURCENTAGE, MONTANT_FIXE
    private double valeur;           // Ex: 10.0 (10% ou 10€)
    private java.util.Date dateDebut;
    private java.util.Date dateFin;
    private boolean actif = true;
    private int utilisationMax;      // 0 = illimité
    private int utilisationActuelle;
}