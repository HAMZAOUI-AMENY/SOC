package com.coworking.rest.controller;

import com.coworking.rest.model.*;
import com.coworking.rest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/clients")
public class ClientEnrichiController {

    @Autowired private ClientRepository clientRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private FavoriRepository favoriRepository;
    @Autowired private EvaluationRepository evaluationRepository;
    @Autowired private EspaceRepository espaceRepository;

    // ==================== FAVORIS ====================
    
    @GetMapping("/{id}/favoris")
    public ResponseEntity<List<Espace>> getFavoris(@PathVariable Long id) {
        List<Favori> favoris = favoriRepository.findByClientId(id);
        List<Espace> espaces = favoris.stream()
            .map(Favori::getEspace)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(espaces);
    }
    
    @PostMapping("/{clientId}/favoris/{espaceId}")
    public ResponseEntity<Favori> ajouterFavori(
            @PathVariable Long clientId,
            @PathVariable Long espaceId) {
        
        Espace espace = espaceRepository.findById(espaceId)
            .orElseThrow(() -> new RuntimeException("Espace non trouvé"));
        
        // Vérifier si déjà en favori
        if (favoriRepository.existsByClientIdAndEspace(clientId, espace)) {
            throw new RuntimeException("Espace déjà dans les favoris");
        }
        
        Favori favori = new Favori(null, clientId, espace, LocalDateTime.now());
        Favori saved = favoriRepository.save(favori);
        
        return ResponseEntity.ok(saved);
    }
    
    @DeleteMapping("/{clientId}/favoris/{espaceId}")
    public ResponseEntity<Void> retirerFavori(
            @PathVariable Long clientId,
            @PathVariable Long espaceId) {
        
        Favori favori = favoriRepository.findByClientIdAndEspaceId(clientId, espaceId)
            .orElseThrow(() -> new RuntimeException("Favori non trouvé"));
        
        favoriRepository.delete(favori);
        return ResponseEntity.noContent().build();
    }
    
    // ==================== HISTORIQUE ET STATISTIQUES ====================
    
    @GetMapping("/{id}/historique")
    public ResponseEntity<List<ReservationDetailleeDTO>> getHistoriqueReservations(@PathVariable Long id) {
        Client client = clientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Client non trouvé"));
        
        List<Reservation> reservations = reservationRepository.findAll().stream()
            .filter(r -> r.getClientId().equals(id))
            .sorted(Comparator.comparing(Reservation::getDebut).reversed())
            .collect(Collectors.toList());
        
        List<ReservationDetailleeDTO> detaillees = reservations.stream()
            .map(r -> creerReservationDetaillee(r, client))
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(detaillees);
    }
    
    @GetMapping("/{id}/statistiques")
    public ResponseEntity<StatistiquesClient> getStatistiquesClient(@PathVariable Long id) {
        Client client = clientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Client non trouvé"));
        
        List<Reservation> reservations = reservationRepository.findAll().stream()
            .filter(r -> r.getClientId().equals(id))
            .collect(Collectors.toList());
        
        StatistiquesClient stats = new StatistiquesClient();
        stats.setClientId(id);
        stats.setNomComplet(client.getPrenom() + " " + client.getNom());
        stats.setNombreReservations(reservations.size());
        
        double montantTotal = reservations.stream()
            .mapToDouble(Reservation::getMontantTotal)
            .sum();
        stats.setMontantTotalDepense(montantTotal);
        
        int heuresTotal = reservations.stream()
            .mapToInt(r -> (int) java.time.Duration.between(r.getDebut(), r.getFin()).toHours())
            .sum();
        stats.setHeuresReservees(heuresTotal);
        
        // Espace préféré
        Map<String, Long> espaceCounts = reservations.stream()
            .collect(Collectors.groupingBy(r -> r.getEspace().getNom(), Collectors.counting()));
        
        if (!espaceCounts.isEmpty()) {
            String espacePreferé = Collections.max(espaceCounts.entrySet(), Map.Entry.comparingByValue()).getKey();
            stats.setEspacePreferé(espacePreferé);
        }
        
        // Note moyenne donnée
        List<Evaluation> evaluations = evaluationRepository.findByClientId(id);
        double noteMoyenne = evaluations.stream()
            .mapToInt(Evaluation::getNote)
            .average()
            .orElse(0.0);
        stats.setNoteMoyenneDonnee(noteMoyenne);
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/{id}/evaluations")
    public ResponseEntity<List<Evaluation>> getEvaluationsClient(@PathVariable Long id) {
        List<Evaluation> evaluations = evaluationRepository.findByClientId(id);
        return ResponseEntity.ok(evaluations);
    }
    
    // ==================== RECOMMANDATIONS ====================
    
    @GetMapping("/{id}/recommandations")
    public ResponseEntity<List<Espace>> getRecommandations(@PathVariable Long id) {
        // Récupérer les espaces similaires aux favoris
        List<Favori> favoris = favoriRepository.findByClientId(id);
        
        if (favoris.isEmpty()) {
            // Si pas de favoris, recommander les espaces les mieux notés
            List<Espace> topEspaces = espaceRepository.findAll().stream()
                .sorted((e1, e2) -> {
                    Double note1 = evaluationRepository.getNoteMoyenneEspace(e1.getId());
                    Double note2 = evaluationRepository.getNoteMoyenneEspace(e2.getId());
                    return Double.compare(note2 != null ? note2 : 0.0, note1 != null ? note1 : 0.0);
                })
                .limit(5)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(topEspaces);
        }
        
        // Trouver des espaces du même type que les favoris
        Set<String> typesFavoris = favoris.stream()
            .map(f -> f.getEspace().getType())
            .collect(Collectors.toSet());
        
        List<Espace> recommandations = espaceRepository.findAll().stream()
            .filter(e -> typesFavoris.contains(e.getType()))
            .filter(e -> favoris.stream().noneMatch(f -> f.getEspace().getId().equals(e.getId())))
            .sorted((e1, e2) -> {
                Double note1 = evaluationRepository.getNoteMoyenneEspace(e1.getId());
                Double note2 = evaluationRepository.getNoteMoyenneEspace(e2.getId());
                return Double.compare(note2 != null ? note2 : 0.0, note1 != null ? note1 : 0.0);
            })
            .limit(5)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(recommandations);
    }
    
    // ==================== MÉTHODES UTILITAIRES ====================
    
    private ReservationDetailleeDTO creerReservationDetaillee(Reservation r, Client client) {
        ReservationDetailleeDTO dto = new ReservationDetailleeDTO();
        dto.setId(r.getId());
        dto.setClientId(r.getClientId());
        dto.setNomClient(client.getPrenom() + " " + client.getNom());
        dto.setEmailClient(client.getEmail());
        dto.setEspaceId(r.getEspace().getId());
        dto.setNomEspace(r.getEspace().getNom());
        dto.setTypeEspace(r.getEspace().getType());
        dto.setDebut(r.getDebut());
        dto.setFin(r.getFin());
        dto.setDureeHeures((int) java.time.Duration.between(r.getDebut(), r.getFin()).toHours());
        dto.setMontantTotal(r.getMontantTotal());
        
        // Déterminer le statut
        LocalDateTime maintenant = LocalDateTime.now();
        if (maintenant.isBefore(r.getDebut())) {
            dto.setStatut("CONFIRMEE");
        } else if (maintenant.isAfter(r.getFin())) {
            dto.setStatut("TERMINEE");
        } else {
            dto.setStatut("EN_COURS");
        }
        
        Double noteEspace = evaluationRepository.getNoteMoyenneEspace(r.getEspace().getId());
        dto.setNoteEspace(noteEspace != null ? noteEspace : 0.0);
        
        return dto;
    }
}
