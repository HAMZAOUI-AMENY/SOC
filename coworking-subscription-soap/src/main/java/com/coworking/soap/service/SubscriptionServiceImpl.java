package com.coworking.soap.service;

import com.coworking.soap.model.*;
import jakarta.jws.WebService;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@WebService(endpointInterface = "com.coworking.soap.service.ISubscriptionService")
public class SubscriptionServiceImpl implements ISubscriptionService {
    
    // ========== Bases de données simulées ==========
    private List<PlanAbonnement> plans = new ArrayList<>();
    private List<Facture> factures = new ArrayList<>();
    private List<FactureDetaillee> facturesDetaillees = new ArrayList<>();
    private List<Abonnement> abonnements = new ArrayList<>();
    private List<Paiement> paiements = new ArrayList<>();
    private List<Remise> remises = new ArrayList<>();
    
    private AtomicLong planIdCounter = new AtomicLong(1);
    private AtomicLong factureIdCounter = new AtomicLong(100);
    private AtomicLong factureDetailleeIdCounter = new AtomicLong(1000);
    private AtomicLong abonnementIdCounter = new AtomicLong(1);
    private AtomicLong paiementIdCounter = new AtomicLong(1);
    private AtomicLong remiseIdCounter = new AtomicLong(1);
    private AtomicLong ligneFactureIdCounter = new AtomicLong(1);

    public SubscriptionServiceImpl() {
        initialiserDonnees();
    }

    private void initialiserDonnees() {
        // Plans de base
        plans.add(new PlanAbonnement(planIdCounter.getAndIncrement(), "Flex 5 Jours", 100.0, 5, "Accès 5 jours/mois"));
        plans.add(new PlanAbonnement(planIdCounter.getAndIncrement(), "Illimité Pro", 300.0, 0, "Accès illimité 24/7"));
        plans.add(new PlanAbonnement(planIdCounter.getAndIncrement(), "Freelance 10 Jours", 180.0, 10, "Idéal pour freelances"));
        plans.add(new PlanAbonnement(planIdCounter.getAndIncrement(), "Entreprise", 500.0, 0, "Pour équipes de 5+ personnes"));
        
        // Remises de bienvenue
        remises.add(new Remise(
            remiseIdCounter.getAndIncrement(),
            "BIENVENUE10",
            "POURCENTAGE",
            10.0,
            new Date(),
            ajouterJours(new Date(), 365),
            true,
            0,
            0
        ));
        
        remises.add(new Remise(
            remiseIdCounter.getAndIncrement(),
            "PROMO50",
            "MONTANT_FIXE",
            50.0,
            new Date(),
            ajouterJours(new Date(), 30),
            true,
            100,
            0
        ));
        
        System.out.println("✅ Service SOAP initialisé avec " + plans.size() + " plans et " + remises.size() + " remises");
    }

    // ==================== MÉTHODES EXISTANTES (RÉTROCOMPATIBILITÉ) ====================
    
    @Override
    public PlanAbonnement creerPlan(PlanAbonnement plan) {
        plan.setId(planIdCounter.getAndIncrement());
        plans.add(plan);
        System.out.println("📋 Plan créé: " + plan.getNomPlan());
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
            System.err.println("❌ Plan non trouvé pour la facturation.");
            return null;
        }

        double tvaRate = 0.20;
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
        System.out.println("💰 Facture générée: " + nouvelleFacture.getIdFacture() + " pour client " + idClient);
        return nouvelleFacture;
    }

    @Override
    public String marquerCommePayee(Long idFacture) {
        Facture f = factures.stream()
            .filter(fact -> fact.getIdFacture().equals(idFacture))
            .findFirst().orElse(null);

        if (f == null) return "Erreur: Facture non trouvée.";
        if (f.isEstPayee()) return "Facture déjà payée.";

        f.setEstPayee(true);
        
        // Mettre à jour aussi la facture détaillée si elle existe
        FactureDetaillee fd = facturesDetaillees.stream()
            .filter(fact -> fact.getIdFacture().equals(idFacture))
            .findFirst().orElse(null);
        
        if (fd != null) {
            fd.setEstPayee(true);
            fd.setStatutPaiement("PAYEE");
            fd.setDatePaiement(new Date());
        }
        
        System.out.println("✅ Facture " + idFacture + " marquée comme payée");
        return "Facture " + idFacture + " marquée comme payée. Montant total: " + (f.getMontantNet() + f.getMontantTVA()) + "€";
    }
    
    @Override
    public List<Facture> getFacturesByClient(Long idClient) {
        return factures.stream()
                .filter(f -> f.getIdClient().equals(idClient))
                .collect(Collectors.toList());
    }

    // ==================== NOUVELLES MÉTHODES ENRICHIES ====================
    
    // ---------- Gestion des Plans ----------
    
    @Override
    public List<PlanAbonnement> getAllPlans() {
        return new ArrayList<>(plans);
    }
    
    @Override
    public PlanAbonnement updatePlan(PlanAbonnement plan) {
        PlanAbonnement existant = getPlanById(plan.getId());
        if (existant != null) {
            existant.setNomPlan(plan.getNomPlan());
            existant.setPrixMensuel(plan.getPrixMensuel());
            existant.setJoursAccesMensuel(plan.getJoursAccesMensuel());
            existant.setDescription(plan.getDescription());
            System.out.println("📝 Plan mis à jour: " + plan.getNomPlan());
            return existant;
        }
        return null;
    }
    
    @Override
    public boolean deletePlan(Long idPlan) {
        boolean removed = plans.removeIf(p -> p.getId().equals(idPlan));
        if (removed) {
            System.out.println("🗑️ Plan supprimé: ID " + idPlan);
        }
        return removed;
    }
    
    // ---------- Gestion des Factures Détaillées ----------
    
    @Override
    public FactureDetaillee genererFactureDetaillee(Long idClient, Long idPlan, String nomClient, String emailClient) {
        PlanAbonnement plan = getPlanById(idPlan);
        if (plan == null) {
            System.err.println("❌ Plan non trouvé");
            return null;
        }

        FactureDetaillee facture = new FactureDetaillee();
        facture.setIdFacture(factureDetailleeIdCounter.getAndIncrement());
        facture.setNumeroFacture(genererNumeroFacture());
        facture.setIdClient(idClient);
        facture.setNomClient(nomClient != null ? nomClient : "Client " + idClient);
        facture.setEmailClient(emailClient);
        facture.setDateEmission(new Date());
        facture.setDateEcheance(ajouterJours(new Date(), 30));
        facture.setStatutPaiement("IMPAYEE");
        
        // Créer la ligne de facturation
        LigneFacture ligne = new LigneFacture();
        ligne.setId(ligneFactureIdCounter.getAndIncrement());
        ligne.setDesignation("Abonnement " + plan.getNomPlan() + " - " + new SimpleDateFormat("MMMM yyyy").format(new Date()));
        ligne.setQuantite(1);
        ligne.setPrixUnitaire(plan.getPrixMensuel());
        ligne.setMontantHT(plan.getPrixMensuel());
        ligne.setTauxTVA(0.20);
        ligne.setMontantTVA(ligne.getMontantHT() * ligne.getTauxTVA());
        ligne.setMontantTTC(ligne.getMontantHT() + ligne.getMontantTVA());
        
        facture.getLignes().add(ligne);
        
        // Calculer les totaux
        calculerTotauxFacture(facture);
        
        facturesDetaillees.add(facture);
        
        // Créer aussi une facture simple pour rétrocompatibilité
        Facture factureSimple = new Facture(
            facture.getIdFacture(),
            idClient,
            idPlan,
            facture.getSousTotal(),
            facture.getMontantTVA(),
            false,
            facture.getDateEmission()
        );
        factures.add(factureSimple);
        
        System.out.println("💰 Facture détaillée générée: " + facture.getNumeroFacture());
        return facture;
    }
    
    @Override
    public FactureDetaillee getFactureDetaillee(Long idFacture) {
        return facturesDetaillees.stream()
                .filter(f -> f.getIdFacture().equals(idFacture))
                .findFirst().orElse(null);
    }
    
    @Override
    public List<FactureDetaillee> getFacturesDetailleesParClient(Long idClient) {
        return facturesDetaillees.stream()
                .filter(f -> f.getIdClient().equals(idClient))
                .collect(Collectors.toList());
    }
    
    @Override
    public String exporterFacturePDF(Long idFacture) {
        FactureDetaillee facture = getFactureDetaillee(idFacture);
        if (facture == null) return "Erreur: Facture non trouvée";
        
        // Simulation d'export PDF
        StringBuilder pdf = new StringBuilder();
        pdf.append("========================================\n");
        pdf.append("           FACTURE\n");
        pdf.append("========================================\n");
        pdf.append("Numéro: ").append(facture.getNumeroFacture()).append("\n");
        pdf.append("Date: ").append(new SimpleDateFormat("dd/MM/yyyy").format(facture.getDateEmission())).append("\n");
        pdf.append("Client: ").append(facture.getNomClient()).append("\n");
        pdf.append("Email: ").append(facture.getEmailClient()).append("\n");
        pdf.append("========================================\n\n");
        
        pdf.append("Détails:\n");
        for (LigneFacture ligne : facture.getLignes()) {
            pdf.append(String.format("- %s x%d @ %.2f€\n", ligne.getDesignation(), ligne.getQuantite(), ligne.getPrixUnitaire()));
        }
        
        pdf.append("\n========================================\n");
        pdf.append(String.format("Sous-total HT: %.2f€\n", facture.getSousTotal()));
        pdf.append(String.format("TVA (20%%): %.2f€\n", facture.getMontantTVA()));
        if (facture.getMontantRemise() > 0) {
            pdf.append(String.format("Remise: -%.2f€\n", facture.getMontantRemise()));
        }
        pdf.append(String.format("TOTAL TTC: %.2f€\n", facture.getMontantTotal()));
        pdf.append("========================================\n");
        
        System.out.println("📄 Facture exportée: " + facture.getNumeroFacture());
        return pdf.toString();
    }
    
    // ---------- Gestion des Abonnements ----------
    
    @Override
    public Abonnement creerAbonnement(Long idClient, Long idPlan, int dureeEnMois) {
        PlanAbonnement plan = getPlanById(idPlan);
        if (plan == null) return null;
        
        Abonnement abonnement = new Abonnement();
        abonnement.setId(abonnementIdCounter.getAndIncrement());
        abonnement.setIdClient(idClient);
        abonnement.setIdPlan(idPlan);
        abonnement.setNomPlan(plan.getNomPlan());
        abonnement.setDateDebut(new Date());
        abonnement.setDateFin(ajouterMois(new Date(), dureeEnMois));
        abonnement.setActif(true);
        abonnement.setStatut("ACTIF");
        abonnement.setJoursRestants(calculerJoursRestants(abonnement.getDateFin()));
        
        abonnements.add(abonnement);
        System.out.println("📅 Abonnement créé pour client " + idClient + ": " + plan.getNomPlan());
        return abonnement;
    }
    
    @Override
    public List<Abonnement> getAbonnementsActifsParClient(Long idClient) {
        Date maintenant = new Date();
        return abonnements.stream()
                .filter(a -> a.getIdClient().equals(idClient))
                .filter(a -> a.isActif())
                .filter(a -> a.getDateFin().after(maintenant))
                .peek(a -> a.setJoursRestants(calculerJoursRestants(a.getDateFin())))
                .collect(Collectors.toList());
    }
    
    @Override
    public Abonnement renouvelerAbonnement(Long idAbonnement) {
        Abonnement ancien = abonnements.stream()
                .filter(a -> a.getId().equals(idAbonnement))
                .findFirst().orElse(null);
        
        if (ancien == null) return null;
        
        // Créer un nouvel abonnement
        Abonnement nouveau = new Abonnement();
        nouveau.setId(abonnementIdCounter.getAndIncrement());
        nouveau.setIdClient(ancien.getIdClient());
        nouveau.setIdPlan(ancien.getIdPlan());
        nouveau.setNomPlan(ancien.getNomPlan());
        nouveau.setDateDebut(ancien.getDateFin());
        nouveau.setDateFin(ajouterMois(ancien.getDateFin(), 1));
        nouveau.setActif(true);
        nouveau.setStatut("ACTIF");
        nouveau.setRenouvellementAuto(ancien.isRenouvellementAuto());
        
        abonnements.add(nouveau);
        System.out.println("🔄 Abonnement renouvelé: " + nouveau.getNomPlan());
        return nouveau;
    }
    
    @Override
    public boolean resilierAbonnement(Long idAbonnement) {
        Abonnement abonnement = abonnements.stream()
                .filter(a -> a.getId().equals(idAbonnement))
                .findFirst().orElse(null);
        
        if (abonnement != null) {
            abonnement.setActif(false);
            abonnement.setStatut("RESILIE");
            System.out.println("❌ Abonnement résilié: ID " + idAbonnement);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean activerRenouvellementAuto(Long idAbonnement, boolean activer) {
        Abonnement abonnement = abonnements.stream()
                .filter(a -> a.getId().equals(idAbonnement))
                .findFirst().orElse(null);
        
        if (abonnement != null) {
            abonnement.setRenouvellementAuto(activer);
            System.out.println("🔄 Renouvellement auto " + (activer ? "activé" : "désactivé") + " pour abonnement " + idAbonnement);
            return true;
        }
        return false;
    }
    
    // ---------- Gestion des Paiements ----------
    
    @Override
    public Paiement enregistrerPaiement(Long idFacture, double montant, String moyenPaiement, String reference) {
        Paiement paiement = new Paiement();
        paiement.setId(paiementIdCounter.getAndIncrement());
        paiement.setIdFacture(idFacture);
        paiement.setMontant(montant);
        paiement.setMoyenPaiement(moyenPaiement);
        paiement.setDatePaiement(new Date());
        paiement.setReference(reference);
        paiement.setStatut("VALIDE");
        
        paiements.add(paiement);
        
        // Marquer la facture comme payée
        marquerCommePayee(idFacture);
        
        System.out.println("💳 Paiement enregistré: " + montant + "€ via " + moyenPaiement);
        return paiement;
    }
    
    @Override
    public List<Paiement> getPaiementsParFacture(Long idFacture) {
        return paiements.stream()
                .filter(p -> p.getIdFacture().equals(idFacture))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Paiement> getPaiementsParClient(Long idClient) {
        Set<Long> facturesClient = facturesDetaillees.stream()
                .filter(f -> f.getIdClient().equals(idClient))
                .map(FactureDetaillee::getIdFacture)
                .collect(Collectors.toSet());
        
        return paiements.stream()
                .filter(p -> facturesClient.contains(p.getIdFacture()))
                .collect(Collectors.toList());
    }
    
    // ---------- Gestion des Remises ----------
    
    @Override
    public Remise creerRemise(Remise remise) {
        remise.setId(remiseIdCounter.getAndIncrement());
        remises.add(remise);
        System.out.println("🎁 Remise créée: " + remise.getCode());
        return remise;
    }
    
    @Override
    public Remise getRemiseParCode(String code) {
        return remises.stream()
                .filter(r -> r.getCode().equalsIgnoreCase(code))
                .filter(Remise::isActif)
                .findFirst().orElse(null);
    }
    
    @Override
    public boolean appliquerRemise(Long idFacture, String codeRemise) {
        FactureDetaillee facture = getFactureDetaillee(idFacture);
        Remise remise = getRemiseParCode(codeRemise);
        
        if (facture == null || remise == null) return false;
        
        // Vérifier les limites d'utilisation
        if (remise.getUtilisationMax() > 0 && remise.getUtilisationActuelle() >= remise.getUtilisationMax()) {
            System.out.println("⚠️ Remise expirée (nombre max d'utilisations atteint)");
            return false;
        }
        
        double montantRemise = 0;
        if (remise.getType().equals("POURCENTAGE")) {
            montantRemise = facture.getSousTotal() * (remise.getValeur() / 100.0);
        } else if (remise.getType().equals("MONTANT_FIXE")) {
            montantRemise = remise.getValeur();
        }
        
        facture.setMontantRemise(montantRemise);
        calculerTotauxFacture(facture);
        
        remise.setUtilisationActuelle(remise.getUtilisationActuelle() + 1);
        
        System.out.println("🎁 Remise appliquée: -" + montantRemise + "€");
        return true;
    }
    
    @Override
    public List<Remise> getRemisesActives() {
        Date maintenant = new Date();
        return remises.stream()
                .filter(Remise::isActif)
                .filter(r -> r.getDateDebut().before(maintenant))
                .filter(r -> r.getDateFin().after(maintenant))
                .collect(Collectors.toList());
    }
    
    // ---------- Statistiques ----------
    
    @Override
    public StatistiquesFacturation getStatistiquesFacturation() {
        StatistiquesFacturation stats = new StatistiquesFacturation();
        
        stats.setNombreFacturesTotal(facturesDetaillees.size());
        stats.setNombreFacturesPayees((int) facturesDetaillees.stream().filter(FactureDetaillee::isEstPayee).count());
        stats.setNombreFacturesImpayees(stats.getNombreFacturesTotal() - stats.getNombreFacturesPayees());
        
        stats.setMontantTotalFacture(facturesDetaillees.stream().mapToDouble(FactureDetaillee::getMontantTotal).sum());
        stats.setMontantTotalEncaisse(facturesDetaillees.stream().filter(FactureDetaillee::isEstPayee).mapToDouble(FactureDetaillee::getMontantTotal).sum());
        stats.setMontantTotalImpaye(stats.getMontantTotalFacture() - stats.getMontantTotalEncaisse());
        
        stats.setTauxPaiement(stats.getNombreFacturesTotal() > 0 ? 
            (stats.getNombreFacturesPayees() * 100.0 / stats.getNombreFacturesTotal()) : 0);
        
        stats.setMoyenneMontantFacture(stats.getNombreFacturesTotal() > 0 ? 
            stats.getMontantTotalFacture() / stats.getNombreFacturesTotal() : 0);
        
        // Plan le plus populaire
        Map<Long, Long> planCounts = abonnements.stream()
                .collect(Collectors.groupingBy(Abonnement::getIdPlan, Collectors.counting()));
        
        if (!planCounts.isEmpty()) {
            Long planPlusPopulaireId = Collections.max(planCounts.entrySet(), Map.Entry.comparingByValue()).getKey();
            stats.setPlanPlusPopulaire(getPlanById(planPlusPopulaireId));
        }
        
        System.out.println("📊 Statistiques générées");
        return stats;
    }
    
    @Override
    public StatistiquesFacturation getStatistiquesFacturationParClient(Long idClient) {
        List<FactureDetaillee> facturesClient = getFacturesDetailleesParClient(idClient);
        
        StatistiquesFacturation stats = new StatistiquesFacturation();
        stats.setNombreFacturesTotal(facturesClient.size());
        stats.setNombreFacturesPayees((int) facturesClient.stream().filter(FactureDetaillee::isEstPayee).count());
        stats.setNombreFacturesImpayees(stats.getNombreFacturesTotal() - stats.getNombreFacturesPayees());
        stats.setMontantTotalFacture(facturesClient.stream().mapToDouble(FactureDetaillee::getMontantTotal).sum());
        stats.setMontantTotalEncaisse(facturesClient.stream().filter(FactureDetaillee::isEstPayee).mapToDouble(FactureDetaillee::getMontantTotal).sum());
        stats.setMontantTotalImpaye(stats.getMontantTotalFacture() - stats.getMontantTotalEncaisse());
        
        return stats;
    }
    
    @Override
    public List<FactureDetaillee> getFacturesEnRetard() {
        Date maintenant = new Date();
        return facturesDetaillees.stream()
                .filter(f -> !f.isEstPayee())
                .filter(f -> f.getDateEcheance().before(maintenant))
                .peek(f -> f.setStatutPaiement("EN_RETARD"))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<FactureDetaillee> getFacturesParPeriode(String dateDebut, String dateFin) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date debut = sdf.parse(dateDebut);
            Date fin = sdf.parse(dateFin);
            
            return facturesDetaillees.stream()
                    .filter(f -> !f.getDateEmission().before(debut) && !f.getDateEmission().after(fin))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("❌ Erreur parsing dates: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public ReponseOperation genererFacturesMensuelles() {
        int nombreFactures = 0;
        for (Abonnement abonnement : abonnements) {
            if (abonnement.isActif() && abonnement.isRenouvellementAuto()) {
                genererFactureDetaillee(
                    abonnement.getIdClient(),
                    abonnement.getIdPlan(),
                    "Client " + abonnement.getIdClient(),
                    null
                );
                nombreFactures++;
            }
        }
        
        System.out.println("📅 Génération mensuelle: " + nombreFactures + " factures créées");
        return new ReponseOperation(true, nombreFactures + " factures générées", null, null);
    }
    
    @Override
    public ReponseOperation envoyerRappelsPaiement() {
        List<FactureDetaillee> facturesEnRetard = getFacturesEnRetard();
        
        for (FactureDetaillee facture : facturesEnRetard) {
            System.out.println("📧 Rappel envoyé à: " + facture.getEmailClient() + " pour facture " + facture.getNumeroFacture());
        }
        
        return new ReponseOperation(true, facturesEnRetard.size() + " rappels envoyés", null, null);
    }
    
    @Override
    public int renouvelerAbonnementsExpires() {
        Date maintenant = new Date();
        int renouveles = 0;
        
        List<Abonnement> aRenouveler = abonnements.stream()
                .filter(Abonnement::isActif)
                .filter(Abonnement::isRenouvellementAuto)
                .filter(a -> a.getDateFin().before(maintenant))
                .collect(Collectors.toList());
        
        for (Abonnement abonnement : aRenouveler) {
            renouvelerAbonnement(abonnement.getId());
            renouveles++;
        }
        
        System.out.println("🔄 " + renouveles + " abonnements renouvelés automatiquement");
        return renouveles;
    }
    
    // ========== MÉTHODES UTILITAIRES ==========
    
    private void calculerTotauxFacture(FactureDetaillee facture) {
        facture.setSousTotal(facture.getLignes().stream().mapToDouble(LigneFacture::getMontantHT).sum());
        facture.setMontantTVA(facture.getLignes().stream().mapToDouble(LigneFacture::getMontantTVA).sum());
        facture.setMontantTotal(facture.getSousTotal() + facture.getMontantTVA() - facture.getMontantRemise());
    }
    
    private String genererNumeroFacture() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
        return "FACT-" + sdf.format(new Date()) + "-" + String.format("%04d", factureDetailleeIdCounter.get());
    }
    
    private Date ajouterJours(Date date, int jours) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, jours);
        return cal.getTime();
    }
    
    private Date ajouterMois(Date date, int mois) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MONTH, mois);
        return cal.getTime();
    }
    
    private int calculerJoursRestants(Date dateFin) {
        long diff = dateFin.getTime() - new Date().getTime();
        return (int) (diff / (1000 * 60 * 60 * 24));
    }
}