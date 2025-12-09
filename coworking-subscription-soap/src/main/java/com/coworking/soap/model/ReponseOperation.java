package com.coworking.soap.model;

import java.io.Serializable;
import jakarta.xml.bind.annotation.*;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class ReponseOperation implements Serializable {
    private boolean succes;
    private String message;
    private String codeErreur;
    private Object donnees;          // Données additionnelles (peut être null)
}