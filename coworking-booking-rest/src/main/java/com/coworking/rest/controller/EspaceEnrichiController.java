// ========== EspaceEnrichiController.java ==========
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
@RequestMapping("/api/v1/espaces")
public class EspaceEnrichiController {

    @Autowired private EspaceRepository espaceRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private EspaceEquipementRepository espaceEquipementRepository;
    @Autowired private EvaluationRepository evaluationRepository;
    @Autowired private EquipementRepository equipementRepository;

    // ==================== RECHERCHE AVANCÉE ====================
    
    @PostMapping("/recherche")
    public ResponseEntity<List<Espace>> rechercheAvancee(@RequestBody RechercheEspaceDTO criteres) {
        List<Espace> espaces = espaceRepository.findAll();
        
        // Filtrer par type
        if (criteres.getType() != null && !criteres.getType().isEmpty()) {
            espaces = espaces.stream()
                .filter(e -> e.getType().equalsIgnoreCase(criteres.getType()))
                .collect(Collectors.toList());
        }
        
        // Filtrer par capacité
        if (criteres.getCapaciteMin() != null) {
            espaces = espaces.stream()
                .filter(e -> e.getCapacite() >= criteres.getCapaciteMin())
                .collect(Collectors.toList());
        }
        
        if (criteres.getCapaciteMax() != null) {
            espaces = espaces.stream()
                .filter(e -> e.getCapacite() <= criteres.getCapaciteMax())
                .collect(Collectors.toList());
        }
        
        // Filtrer par prix
        if (criteres.getPrixMin() != null) {
            espaces = espaces.stream()
                .filter(e -> e.getPrixHeure() >= criteres.getPrixMin())
                .collect(Collectors.toList());
        }
        
        if (criteres.getPrixMax() != null) {
            espaces = espaces.stream()
                .filter(e -> e.getPrixHeure() <= criteres.getPrixMax())
                .collect(Collectors.toList());
        }
        
        // Filtrer par disponibilité
        if (criteres.getDateDebut() != null && criteres.getDateFin() != null) {
            List<Reservation> reservations = reservationRepository
                .findOverlappingReservations(criteres.getDateDebut(), criteres.getDateFin());
            
            Set<Long> espacesReserves = reservations.stream()
                .map(r -> r.getEspace().getId())
                .collect(Collectors.toSet());
            
            espaces = espaces.stream()
                .filter(e -> !espacesReserves.contains(e.getId()))
                .collect(Collectors.toList());
        }
        
        // Filtrer par note minimale
        if (criteres.getNoteMin() != null) {
            espaces = espaces.stream()
                .filter(e -> {
                    Double note = evaluationRepository.getNoteMoyenneEspace(e.getId());
                    return note != null && note >= criteres.getNoteMin();
                })
                .collect(Collectors.toList());
        }
        
        // Tri
        if (criteres.getTriPar() != null) {
            espaces = trierEspaces(espaces, criteres.getTriPar(), criteres.getOrdre());
        }
        
        return ResponseEntity.ok(espaces);
    }
    
    // ==================== DISPONIBILITÉS ====================
    
    @GetMapping("/{id}/disponibilites")
    public ResponseEntity<List<DisponibiliteEspace>> getDisponibilites(
            @PathVariable Long id,
            @RequestParam LocalDateTime dateDebut,
            @RequestParam LocalDateTime dateFin) {
        
        Espace espace = espaceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Espace non trouvé"));
        
        List<Reservation> reservations = reservationRepository
            .findOverlappingReservations(dateDebut, dateFin)
            .stream()
            .filter(r -> r.getEspace().getId().equals(id))
            .collect(Collectors.toList());
        
        List<DisponibiliteEspace> disponibilites = new ArrayList<>();
        
        LocalDateTime current = dateDebut;
        for (Reservation reservation : reservations) {
            if (current.isBefore(reservation.getDebut())) {
                disponibilites.add(new DisponibiliteEspace(
                    id, espace.getNom(), espace.getType(),
                    current, reservation.getDebut(), true, null
                ));
            }
            disponibilites.add(new DisponibiliteEspace(
                id, espace.getNom(), espace.getType(),
                reservation.getDebut(), reservation.getFin(), false, "RESERVE"
            ));
            current = reservation.getFin();
        }
        
        if (current.isBefore(dateFin)) {
            disponibilites.add(new DisponibiliteEspace(
                id, espace.getNom(), espace.getType(),
                current, dateFin, true, null
            ));
        }
        
        return ResponseEntity.ok(disponibilites);
    }
    
    @GetMapping("/disponibles")
    public ResponseEntity<List<Espace>> getEspacesDisponibles(
            @RequestParam LocalDateTime dateDebut,
            @RequestParam LocalDateTime dateFin) {
        
        List<Reservation> reservations = reservationRepository
            .findOverlappingReservations(dateDebut, dateFin);
        
        Set<Long> espacesReserves = reservations.stream()
            .map(r -> r.getEspace().getId())
            .collect(Collectors.toSet());
        
        List<Espace> espacesDisponibles = espaceRepository.findAll().stream()
            .filter(e -> !espacesReserves.contains(e.getId()))
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(espacesDisponibles);
    }
    
    // ==================== ÉQUIPEMENTS ====================
    
    @GetMapping("/{id}/equipements")
    public ResponseEntity<List<Equipement>> getEquipementsEspace(@PathVariable Long id) {
        Espace espace = espaceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Espace non trouvé"));
        
        List<Equipement> equipements = espaceEquipementRepository.findByEspace(espace)
            .stream()
            .map(EspaceEquipement::getEquipement)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(equipements);
    }
    
    @PostMapping("/{id}/equipements/{equipementId}")
    public ResponseEntity<EspaceEquipement> ajouterEquipement(
            @PathVariable Long id,
            @PathVariable Long equipementId,
            @RequestParam int quantite) {
        
        Espace espace = espaceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Espace non trouvé"));
        Equipement equipement = equipementRepository.findById(equipementId)
            .orElseThrow(() -> new RuntimeException("Équipement non trouvé"));
        
        EspaceEquipement espaceEquipement = new EspaceEquipement(null, espace, equipement, quantite);
        EspaceEquipement saved = espaceEquipementRepository.save(espaceEquipement);
        
        return ResponseEntity.ok(saved);
    }
    
    // ==================== ÉVALUATIONS ====================
    
    @GetMapping("/{id}/evaluations")
    public ResponseEntity<List<Evaluation>> getEvaluationsEspace(@PathVariable Long id) {
        Espace espace = espaceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Espace non trouvé"));
        
        List<Evaluation> evaluations = evaluationRepository.findByEspace(espace);
        return ResponseEntity.ok(evaluations);
    }
    
    @GetMapping("/{id}/note-moyenne")
    public ResponseEntity<Map<String, Object>> getNoteMoyenneEspace(@PathVariable Long id) {
        Double noteMoyenne = evaluationRepository.getNoteMoyenneEspace(id);
        Long nombreEvaluations = evaluationRepository.getNombreEvaluationsEspace(id);
        
        Map<String, Object> resultat = new HashMap<>();
        resultat.put("espaceId", id);
        resultat.put("noteMoyenne", noteMoyenne != null ? noteMoyenne : 0.0);
        resultat.put("nombreEvaluations", nombreEvaluations);
        
        return ResponseEntity.ok(resultat);
    }
    
    @PostMapping("/{id}/evaluer")
    public ResponseEntity<Evaluation> evaluerEspace(
            @PathVariable Long id,
            @RequestBody Evaluation evaluation) {
        
        Espace espace = espaceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Espace non trouvé"));
        
        evaluation.setEspace(espace);
        evaluation.setDateEvaluation(LocalDateTime.now());
        
        Evaluation saved = evaluationRepository.save(evaluation);
        return ResponseEntity.ok(saved);
    }
    
    // ==================== STATISTIQUES ====================
    
    @GetMapping("/{id}/statistiques")
    public ResponseEntity<StatistiquesEspace> getStatistiquesEspace(@PathVariable Long id) {
        Espace espace = espaceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Espace non trouvé"));
        
        List<Reservation> reservations = reservationRepository.findAll().stream()
            .filter(r -> r.getEspace().getId().equals(id))
            .collect(Collectors.toList());
        
        StatistiquesEspace stats = new StatistiquesEspace();
        stats.setEspaceId(id);
        stats.setNomEspace(espace.getNom());
        stats.setNombreReservations(reservations.size());
        
        double revenuTotal = reservations.stream()
            .mapToDouble(Reservation::getMontantTotal)
            .sum();
        stats.setRevenuTotal(revenuTotal);
        stats.setRevenuMoyen(reservations.isEmpty() ? 0 : revenuTotal / reservations.size());
        
        Double noteAvis = evaluationRepository.getNoteMoyenneEspace(id);
        stats.setNoteAvis(noteAvis != null ? noteAvis : 0.0);
        stats.setNombreAvis(evaluationRepository.getNombreEvaluationsEspace(id).intValue());
        
        // Client fidèle
        Map<Long, Long> clientCounts = reservations.stream()
            .collect(Collectors.groupingBy(Reservation::getClientId, Collectors.counting()));
        
        if (!clientCounts.isEmpty()) {
            Long clientFidele = Collections.max(clientCounts.entrySet(), Map.Entry.comparingByValue()).getKey();
            stats.setClientFidele(clientFidele);
        }
        
        // Taux d'occupation (simulation sur 30 jours)
        double tauxOccupation = (reservations.size() * 100.0) / (30 * 24); // 30 jours * 24h
        stats.setTauxOccupation(Math.min(tauxOccupation, 100.0));
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/top-notes")
    public ResponseEntity<List<Map<String, Object>>> getTopEspacesParNote(@RequestParam(defaultValue = "10") int limit) {
        List<Espace> espaces = espaceRepository.findAll();
        
        List<Map<String, Object>> topEspaces = espaces.stream()
            .map(e -> {
                Map<String, Object> map = new HashMap<>();
                map.put("espace", e);
                Double note = evaluationRepository.getNoteMoyenneEspace(e.getId());
                map.put("noteMoyenne", note != null ? note : 0.0);
                return map;
            })
            .sorted((a, b) -> Double.compare((Double) b.get("noteMoyenne"), (Double) a.get("noteMoyenne")))
            .limit(limit)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(topEspaces);
    }
    
    // ==================== MÉTHODES UTILITAIRES ====================
    
    private List<Espace> trierEspaces(List<Espace> espaces, String triPar, String ordre) {
        Comparator<Espace> comparator = switch (triPar.toLowerCase()) {
            case "prix" -> Comparator.comparing(Espace::getPrixHeure);
            case "capacite" -> Comparator.comparing(Espace::getCapacite);
            case "note" -> Comparator.comparing(e -> {
                Double note = evaluationRepository.getNoteMoyenneEspace(e.getId());
                return note != null ? note : 0.0;
            });
            default -> Comparator.comparing(Espace::getNom);
        };
        
        if ("desc".equalsIgnoreCase(ordre)) {
            comparator = comparator.reversed();
        }
        
        return espaces.stream().sorted(comparator).collect(Collectors.toList());
    }
}