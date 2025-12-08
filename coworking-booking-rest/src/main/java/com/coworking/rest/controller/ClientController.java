package com.coworking.rest.controller;

import com.coworking.rest.model.Client;
import com.coworking.rest.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/clients") // Endpoint dédié aux clients
public class ClientController {

    @Autowired
    private ClientRepository clientRepository;

    // POST: Créer un nouveau client (C de CRUD)
    // POST http://localhost:8082/api/v1/clients
    @PostMapping
    public ResponseEntity<Client> createClient(@RequestBody Client client) {
        Client newClient = clientRepository.save(client);
        return new ResponseEntity<>(newClient, HttpStatus.CREATED); // 201 Created
    }

    // GET: Lire tous les clients (R de CRUD)
    // GET http://localhost:8082/api/v1/clients
    @GetMapping
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    // GET: Lire un client par ID (R de CRUD)
    // GET http://localhost:8082/api/v1/clients/1
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        return clientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build()); // 404 Not Found
    }
    
    // GET: Richesse : Chercher un client par email
    // GET http://localhost:8082/api/v1/clients/search?email=test@mail.com
    @GetMapping("/search")
    public ResponseEntity<Client> getClientByEmail(@RequestParam String email) {
        return clientRepository.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PUT: Mettre à jour un client existant (U de CRUD)
    // PUT http://localhost:8082/api/v1/clients/1
    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable Long id, @RequestBody Client clientDetails) {
        return clientRepository.findById(id)
                .map(client -> {
                    client.setNom(clientDetails.getNom());
                    client.setPrenom(clientDetails.getPrenom());
                    client.setEmail(clientDetails.getEmail());
                    client.setTelephone(clientDetails.getTelephone());
                    // On ne modifie pas l'abonnement ici, c'est le rôle du service SOAP/orchestration
                    
                    Client updatedClient = clientRepository.save(client);
                    return ResponseEntity.ok(updatedClient); // 200 OK
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE: Supprimer un client (D de CRUD)
    // DELETE http://localhost:8082/api/v1/clients/1
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteClient(@PathVariable Long id) {
        try {
            clientRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}