package com.coworking.soap.service;

import com.coworking.soap.model.Facture;
import com.coworking.soap.model.PlanAbonnement;
import jakarta.jws.WebService;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@WebService(endpointInterface = "com.coworking.soap.service.ISubscriptionService")
public class SubscriptionServiceImpl implements ISubscriptionService {
    
    // Simule la base de données
    private List<PlanAbonnement> plans = new ArrayList<>();
    private List<Facture> factures = new ArrayList<>();
    private AtomicLong planIdCounter = new AtomicLong(1);
    private AtomicLong factureIdCounter = new AtomicLong(100);

    public SubscriptionServiceImpl() {
        // Initialisation des données
        plans.add(new PlanAbonnement(planIdCounter.getAndIncrement(), "Flex 5 Jours", 100.0, 5, "Accès 5 jours/mois"));
        plans.add(new PlanAbonnement(planIdCounter.getAndIncrement(), "Illimité Pro", 300.0, 0, "Accès illimité 24/7"));
    }

    @Override
    public PlanAbonnement creerPlan(PlanAbonnement plan) {
        plan.setId(planIdCounter.getAndIncrement());
        plans.add(plan);
        return plan;
    }

    @Override
    public PlanAbonnement getPlanById(Long idPlan) {
        return plans.stream()
                .filter(p -> p.getId().equals(idPlan))
                .findFirst().orElse(null);
    }

    @Override
    public Facture genererFacture(Long idClient, Long idPlan) {
        PlanAbonnement plan = getPlanById(idPlan);
        if (plan == null) {
            System.err.println("Plan non trouvé pour la facturation.");
            return null;
        }

        // Logique de calcul (richesse métier)
        double tvaRate = 0.20; // TVA à 20%
        double montantNet = plan.getPrixMensuel();
        double montantTVA = montantNet * tvaRate;

        Facture nouvelleFacture = new Facture(
            factureIdCounter.getAndIncrement(),
            idClient,
            idPlan,
            montantNet,
            montantTVA,
            false,
            new Date()
        );
        factures.add(nouvelleFacture);
        return nouvelleFacture;
    }

    @Override
    public String marquerCommePayee(Long idFacture) {
        Facture f = factures.stream()
            .filter(fact -> fact.getIdFacture().equals(idFacture))
            .findFirst().orElse(null);

        if (f == null) return "Erreur: Facture non trouvée.";
        
        // Richesse métier : Mise à jour critique
        if (f.isEstPayee()) return "Facture déjà payée.";

        f.setEstPayee(true);
        return "Facture " + idFacture + " marquée comme payée. Montant total: " + (f.getMontantNet() + f.getMontantTVA()) + ".";
    }
    
    @Override
    public List<Facture> getFacturesByClient(Long idClient) {
        return factures.stream()
                .filter(f -> f.getIdClient().equals(idClient))
                .collect(Collectors.toList());
    }
}