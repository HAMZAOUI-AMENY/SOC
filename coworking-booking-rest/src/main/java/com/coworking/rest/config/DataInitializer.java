package com.coworking.rest.config;

import com.coworking.rest.model.*;
import com.coworking.rest.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private EspaceRepository espaceRepository;
    @Autowired private ClientRepository clientRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private EquipementRepository equipementRepository;
    @Autowired private EspaceEquipementRepository espaceEquipementRepository;
    @Autowired private EvaluationRepository evaluationRepository;
    @Autowired private FavoriRepository favoriRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n========================================");
        System.out.println("🚀 Initialisation du Service REST Enrichi");
        System.out.println("========================================\n");

        // ==================== ESPACES ====================
        System.out.println("📋 Création des Espaces...");
        
        Espace espace1 = new Espace(null, "Bureau Privé Calme", "BUREAU_PRIVE", 4, 30.0);
        Espace espace2 = new Espace(null, "Grande Salle de Projet", "SALLE_REUNION", 15, 75.0);
        Espace espace3 = new Espace(null, "Poste Open Space Express", "OPEN_SPACE", 1, 10.0);
        Espace espace4 = new Espace(null, "Salle de Conférence Premium", "SALLE_REUNION", 30, 120.0);
        Espace espace5 = new Espace(null, "Bureau Partagé Cosy", "OPEN_SPACE", 6, 15.0);
        
        espace1 = espaceRepository.save(espace1); 
        espace2 = espaceRepository.save(espace2);
        espace3 = espaceRepository.save(espace3);
        espace4 = espaceRepository.save(espace4);
        espace5 = espaceRepository.save(espace5);

        System.out.println("   ✅ 5 Espaces créés");

        // ==================== CLIENTS ====================
        System.out.println("👥 Création des Clients...");
        
        Client client1 = new Client(null, "Dupont", "Alice", "alice@test.com", "0611223344", 1L); 
        Client client2 = new Client(null, "Martin", "Julien", "julien@test.com", "0755667788", 2L);
        Client client3 = new Client(null, "Bernard", "Sophie", "sophie@test.com", "0633445566", 1L);
        
        client1 = clientRepository.save(client1);
        client2 = clientRepository.save(client2);
        client3 = clientRepository.save(client3);
        
        System.out.println("   ✅ 3 Clients créés");

        // ==================== ÉQUIPEMENTS ====================
        System.out.println("🔧 Création des Équipements...");
        
        Equipement eq1 = new Equipement(null, "Projecteur HD", "ELECTRONIQUE", true, 10, "Projecteur haute définition");
        Equipement eq2 = new Equipement(null, "Tableau Blanc", "MOBILIER", true, 20, "Tableau blanc effaçable");
        Equipement eq3 = new Equipement(null, "WiFi Premium", "RESEAU", true, 100, "Connexion haut débit");
        Equipement eq4 = new Equipement(null, "Écran 4K", "ELECTRONIQUE", true, 5, "Écran 55 pouces");
        Equipement eq5 = new Equipement(null, "Visioconférence", "ELECTRONIQUE", true, 8, "Système de visioconférence");
        
        eq1 = equipementRepository.save(eq1);
        eq2 = equipementRepository.save(eq2);
        eq3 = equipementRepository.save(eq3);
        eq4 = equipementRepository.save(eq4);
        eq5 = equipementRepository.save(eq5);
        
        System.out.println("   ✅ 5 Équipements créés");

        // ==================== ESPACES-ÉQUIPEMENTS ====================
        System.out.println("🔗 Association Espaces-Équipements...");
        
        // Salle de Conférence Premium (tout équipé)
        espaceEquipementRepository.save(new EspaceEquipement(null, espace4, eq1, 2));
        espaceEquipementRepository.save(new EspaceEquipement(null, espace4, eq2, 2));
        espaceEquipementRepository.save(new EspaceEquipement(null, espace4, eq3, 1));
        espaceEquipementRepository.save(new EspaceEquipement(null, espace4, eq4, 2));
        espaceEquipementRepository.save(new EspaceEquipement(null, espace4, eq5, 1));
        
        // Grande Salle de Projet
        espaceEquipementRepository.save(new EspaceEquipement(null, espace2, eq1, 1));
        espaceEquipementRepository.save(new EspaceEquipement(null, espace2, eq2, 3));
        espaceEquipementRepository.save(new EspaceEquipement(null, espace2, eq3, 1));
        
        // Bureau Privé
        espaceEquipementRepository.save(new EspaceEquipement(null, espace1, eq3, 1));
        espaceEquipementRepository.save(new EspaceEquipement(null, espace1, eq2, 1));
        
        System.out.println("   ✅ Équipements associés aux espaces");

        // ==================== RÉSERVATIONS ====================
        System.out.println("📅 Création des Réservations...");
        
        LocalDateTime debut1 = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime fin1 = debut1.plusHours(4);
        double montant1 = 4 * espace1.getPrixHeure();
        
        Reservation reservation1 = new Reservation(null, client1.getId(), debut1, fin1, montant1, espace1);
        reservationRepository.save(reservation1);
        
        // Réservation passée pour avoir de l'historique
        LocalDateTime debut2 = LocalDateTime.now().minusDays(5).withHour(14).withMinute(0);
        LocalDateTime fin2 = debut2.plusHours(3);
        double montant2 = 3 * espace2.getPrixHeure();
        
        Reservation reservation2 = new Reservation(null, client1.getId(), debut2, fin2, montant2, espace2);
        reservationRepository.save(reservation2);
        
        // Réservation de client 2
        LocalDateTime debut3 = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0);
        LocalDateTime fin3 = debut3.plusHours(6);
        double montant3 = 6 * espace4.getPrixHeure();
        
        Reservation reservation3 = new Reservation(null, client2.getId(), debut3, fin3, montant3, espace4);
        reservationRepository.save(reservation3);
        
        System.out.println("   ✅ 3 Réservations créées");

        // ==================== ÉVALUATIONS ====================
        System.out.println("⭐ Création des Évaluations...");
        
        Evaluation eval1 = new Evaluation(null, espace1, client1.getId(), 5, 
            "Excellent bureau, très calme et bien équipé !", LocalDateTime.now().minusDays(3),
            5, 5, 4, 5);
        evaluationRepository.save(eval1);
        
        Evaluation eval2 = new Evaluation(null, espace2, client1.getId(), 4, 
            "Très bonne salle, spacieuse et lumineuse", LocalDateTime.now().minusDays(4),
            4, 4, 5, 4);
        evaluationRepository.save(eval2);
        
        Evaluation eval3 = new Evaluation(null, espace4, client2.getId(), 5, 
            "Parfait pour nos réunions d'équipe !", LocalDateTime.now().minusDays(1),
            5, 5, 5, 5);
        evaluationRepository.save(eval3);
        
        Evaluation eval4 = new Evaluation(null, espace1, client3.getId(), 4, 
            "Bon rapport qualité/prix", LocalDateTime.now().minusDays(2),
            4, 3, 4, 4);
        evaluationRepository.save(eval4);
        
        System.out.println("   ✅ 4 Évaluations créées");

        // ==================== FAVORIS ====================
        System.out.println("❤️  Création des Favoris...");
        
        favoriRepository.save(new Favori(null, client1.getId(), espace1, LocalDateTime.now().minusDays(10)));
        favoriRepository.save(new Favori(null, client1.getId(), espace2, LocalDateTime.now().minusDays(8)));
        favoriRepository.save(new Favori(null, client2.getId(), espace4, LocalDateTime.now().minusDays(5)));
        
        System.out.println("   ✅ 3 Favoris créés");

        // ==================== RÉSUMÉ ====================
        System.out.println("\n========================================");
        System.out.println("✅ Initialisation Terminée avec Succès !");
        System.out.println("========================================");
        System.out.println("📊 Données créées :");
        System.out.println("   • 5 Espaces");
        System.out.println("   • 3 Clients");
        System.out.println("   • 5 Équipements");
        System.out.println("   • 3 Réservations");
        System.out.println("   • 4 Évaluations");
        System.out.println("   • 3 Favoris");
        System.out.println("\n🌐 Service REST prêt sur http://localhost:8082");
        System.out.println("========================================\n");
    }
}