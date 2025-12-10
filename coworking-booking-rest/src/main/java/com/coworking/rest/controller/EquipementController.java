
// ========== EquipementController.java ==========
package com.coworking.rest.controller;

import com.coworking.rest.model.Equipement;
import com.coworking.rest.repository.EquipementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/equipements")
public class EquipementController {

    @Autowired
    private EquipementRepository equipementRepository;

    @GetMapping
    public List<Equipement> getAllEquipements() {
        return equipementRepository.findAll();
    }

    @GetMapping("/disponibles")
    public List<Equipement> getEquipementsDisponibles() {
        return equipementRepository.findByDisponible(true);
    }

    @GetMapping("/type/{type}")
    public List<Equipement> getEquipementsByType(@PathVariable String type) {
        return equipementRepository.findByType(type);
    }

    @PostMapping
    public ResponseEntity<Equipement> createEquipement(@RequestBody Equipement equipement) {
        Equipement saved = equipementRepository.save(equipement);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Equipement> updateEquipement(
            @PathVariable Long id,
            @RequestBody Equipement details) {
        
        return equipementRepository.findById(id)
            .map(equipement -> {
                equipement.setNom(details.getNom());
                equipement.setType(details.getType());
                equipement.setDisponible(details.isDisponible());
                equipement.setQuantite(details.getQuantite());
                equipement.setDescription(details.getDescription());
                Equipement updated = equipementRepository.save(equipement);
                return ResponseEntity.ok(updated);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipement(@PathVariable Long id) {
        equipementRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}