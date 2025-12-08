package com.coworking.soap.model;
import java.io.Serializable;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class Facture implements Serializable {
    private Long idFacture;
    private Long idClient;
    private Long idPlan;
    private double montantNet;
    private double montantTVA;
    private boolean estPayee = false;
    private java.util.Date dateEmission;
}