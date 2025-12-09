package com.coworking.soap.model;

import java.io.Serializable;
import jakarta.xml.bind.annotation.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class Abonnement implements Serializable {
    private Long id;
    private Long idClient;
    private Long idPlan;
    private String nomPlan;          // Pour affichage
    private java.util.Date dateDebut;
    private java.util.Date dateFin;
    private boolean actif = true;
    private boolean renouvellementAuto = false;
    private int joursRestants;       // Calculé dynamiquement
    private String statut;           // ACTIF, EXPIRE, SUSPENDU, RESILIE
}