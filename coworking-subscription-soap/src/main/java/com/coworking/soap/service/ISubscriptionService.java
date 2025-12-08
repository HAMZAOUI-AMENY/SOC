package com.coworking.soap.service;

import com.coworking.soap.model.PlanAbonnement;
import com.coworking.soap.model.Facture;
import jakarta.jws.*;
import jakarta.jws.soap.SOAPBinding;

import java.util.List;

@WebService(name = "SubscriptionServicePort")
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT)
public interface ISubscriptionService {

    // 1. Créer un nouveau plan d'abonnement
    @WebMethod
    PlanAbonnement creerPlan(@WebParam(name = "plan") PlanAbonnement plan);

    // 2. Richesse : Générer une facture pour un client donné et un plan
    @WebMethod
    Facture genererFacture(
            @WebParam(name = "clientId") Long idClient,
            @WebParam(name = "planId") Long idPlan);

    // 3. Richesse : Mettre à jour le statut de paiement
    @WebMethod
    String marquerCommePayee(@WebParam(name = "factureId") Long idFacture);
    
    // 4. Consultation
    @WebMethod
    PlanAbonnement getPlanById(@WebParam(name = "planId") Long idPlan);

    @WebMethod
    List<Facture> getFacturesByClient(@WebParam(name = "clientId") Long idClient);
}