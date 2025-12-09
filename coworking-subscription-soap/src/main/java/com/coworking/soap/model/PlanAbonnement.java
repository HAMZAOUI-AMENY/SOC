package com.coworking.soap.model;
import java.io.Serializable;
import jakarta.xml.bind.annotation.*; // Assurez-vous d'importer jakarta

// 1. PlanAbonnement (Ex: Flex, IllimitÃ©, 5 jours/mois)
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class PlanAbonnement implements Serializable {
    private Long id;
    private String nomPlan;
    private double prixMensuel;
    private int joursAccesMensuel; // 0 pour illimitÃ©
    private String description;
}