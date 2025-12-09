package com.coworking.soap.service;

import com.coworking.soap.model.*;
import jakarta.jws.*;
import jakarta.jws.soap.SOAPBinding;

import java.util.List;

@WebService(name = "SubscriptionServicePort")
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT)
public interface ISubscriptionService {

    // ==================== MÉTHODES EXISTANTES (NE PAS TOUCHER) ====================
    // Ces méthodes restent EXACTEMENT identiques pour la rétrocompatibilité
    
    @WebMethod
    PlanAbonnement creerPlan(@WebParam(name = "plan") PlanAbonnement plan);

    @WebMethod
    Facture genererFacture(
            @WebParam(name = "clientId") Long idClient,
            @WebParam(name = "planId") Long idPlan);

    @WebMethod
    String marquerCommePayee(@WebParam(name = "factureId") Long idFacture);
    
    @WebMethod
    PlanAbonnement getPlanById(@WebParam(name = "planId") Long idPlan);

    @WebMethod
    List<Facture> getFacturesByClient(@WebParam(name = "clientId") Long idClient);

    // ==================== NOUVELLES MÉTHODES ENRICHIES ====================
    
    // ---------- Gestion des Plans ----------
    
    @WebMethod
    List<PlanAbonnement> getAllPlans();
    
    @WebMethod
    PlanAbonnement updatePlan(@WebParam(name = "plan") PlanAbonnement plan);
    
    @WebMethod
    boolean deletePlan(@WebParam(name = "planId") Long idPlan);
    
    // ---------- Gestion des Factures Détaillées ----------
    
    @WebMethod
    FactureDetaillee genererFactureDetaillee(
            @WebParam(name = "clientId") Long idClient,
            @WebParam(name = "planId") Long idPlan,
            @WebParam(name = "nomClient") String nomClient,
            @WebParam(name = "emailClient") String emailClient);
    
    @WebMethod
    FactureDetaillee getFactureDetaillee(@WebParam(name = "factureId") Long idFacture);
    
    @WebMethod
    List<FactureDetaillee> getFacturesDetailleesParClient(@WebParam(name = "clientId") Long idClient);
    
    @WebMethod
    String exporterFacturePDF(@WebParam(name = "factureId") Long idFacture);
    
    // ---------- Gestion des Abonnements ----------
    
    @WebMethod
    Abonnement creerAbonnement(
            @WebParam(name = "clientId") Long idClient,
            @WebParam(name = "planId") Long idPlan,
            @WebParam(name = "dureeEnMois") int dureeEnMois);
    
    @WebMethod
    List<Abonnement> getAbonnementsActifsParClient(@WebParam(name = "clientId") Long idClient);
    
    @WebMethod
    Abonnement renouvelerAbonnement(@WebParam(name = "abonnementId") Long idAbonnement);
    
    @WebMethod
    boolean resilierAbonnement(@WebParam(name = "abonnementId") Long idAbonnement);
    
    @WebMethod
    boolean activerRenouvellementAuto(
            @WebParam(name = "abonnementId") Long idAbonnement,
            @WebParam(name = "activer") boolean activer);
    
    // ---------- Gestion des Paiements ----------
    
    @WebMethod
    Paiement enregistrerPaiement(
            @WebParam(name = "factureId") Long idFacture,
            @WebParam(name = "montant") double montant,
            @WebParam(name = "moyenPaiement") String moyenPaiement,
            @WebParam(name = "reference") String reference);
    
    @WebMethod
    List<Paiement> getPaiementsParFacture(@WebParam(name = "factureId") Long idFacture);
    
    @WebMethod
    List<Paiement> getPaiementsParClient(@WebParam(name = "clientId") Long idClient);
    
    // ---------- Gestion des Remises ----------
    
    @WebMethod
    Remise creerRemise(@WebParam(name = "remise") Remise remise);
    
    @WebMethod
    Remise getRemiseParCode(@WebParam(name = "code") String code);
    
    @WebMethod
    boolean appliquerRemise(
            @WebParam(name = "factureId") Long idFacture,
            @WebParam(name = "codeRemise") String codeRemise);
    
    @WebMethod
    List<Remise> getRemisesActives();
    
    // ---------- Statistiques et Reporting ----------
    
    @WebMethod
    StatistiquesFacturation getStatistiquesFacturation();
    
    @WebMethod
    StatistiquesFacturation getStatistiquesFacturationParClient(@WebParam(name = "clientId") Long idClient);
    
    @WebMethod
    List<FactureDetaillee> getFacturesEnRetard();
    
    @WebMethod
    List<FactureDetaillee> getFacturesParPeriode(
            @WebParam(name = "dateDebut") String dateDebut,
            @WebParam(name = "dateFin") String dateFin);
    
    // ---------- Opérations en Masse ----------
    
    @WebMethod
    ReponseOperation genererFacturesMensuelles();
    
    @WebMethod
    ReponseOperation envoyerRappelsPaiement();
    
    @WebMethod
    int renouvelerAbonnementsExpires();
}