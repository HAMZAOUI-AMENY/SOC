package com.coworking.rest.controller;

import com.coworking.rest.model.Espace;
import com.coworking.rest.repository.EspaceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/espaces") // Endpoint dédié aux Espaces
public class EspaceController {

    @Autowired
    private EspaceRepository espaceRepository;

    // POST: Créer un nouvel espace (C de CRUD)
    @PostMapping
    public ResponseEntity<Espace> createEspace(@RequestBody Espace espace) {
        Espace newEspace = espaceRepository.save(espace);
        return new ResponseEntity<>(newEspace, HttpStatus.CREATED); 
    }

    // GET: Lire tous les espaces (R de CRUD - All)
    @GetMapping
    public List<Espace> getAllEspaces() {
        return espaceRepository.findAll();
    }
    
    // GET: Lire un espace par ID (R de CRUD - One)
    @GetMapping("/{id}")
    public ResponseEntity<Espace> getEspaceById(@PathVariable Long id) {
        return espaceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build()); 
    }

    // PUT: Mettre à jour un espace existant (U de CRUD)
    @PutMapping("/{id}")
    public ResponseEntity<Espace> updateEspace(@PathVariable Long id, @RequestBody Espace detailsEspace) {
        return espaceRepository.findById(id)
            .map(espace -> {
                // Mise à jour des champs
                espace.setNom(detailsEspace.getNom());
                espace.setType(detailsEspace.getType());
                espace.setCapacite(detailsEspace.getCapacite());
                espace.setPrixHeure(detailsEspace.getPrixHeure());
                
                Espace updatedEspace = espaceRepository.save(espace);
                return ResponseEntity.ok(updatedEspace);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE: Supprimer un Espace (D de CRUD)
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteEspace(@PathVariable Long id) {
        try {
            espaceRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}