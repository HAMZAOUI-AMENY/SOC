package com.coworking.grpc.client;

import com.coworking.grpc.*;
import com.coworking.grpc.proto.*;
import com.google.protobuf.Empty; // CORRECTION: Import de la bonne classe Empty de Protobuf

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class GrpcClientTest {

    public static void main(String[] args) throws Exception {
        // Créer le canal de communication
        ManagedChannel channel = ManagedChannelBuilder
            .forAddress("localhost", 9090)
            .usePlaintext()
            .build();

        try {
            // Test 1: Créer une alerte
            testCreateAlerte(channel);
            
            // Test 2: Lister les alertes
            testListAlertes(channel);
            
            // Test 3: Stream d'alertes critiques
            testStreamAlertesCritiques(channel);
            
            // Test 4: Créer un incident
            testCreateIncident(channel);
            
            // Test 5: Batch d'incidents
            testBatchIncidents(channel);
            
            // Test 6: Statistiques
            testStatistiques(channel);
            
        } finally {
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    // ========== TEST 1 : Créer une alerte ==========
    
    private static void testCreateAlerte(ManagedChannel channel) {
        System.out.println("\n========== TEST: Créer une alerte ==========");
        
        AlerteServiceGrpc.AlerteServiceBlockingStub stub = AlerteServiceGrpc.newBlockingStub(channel);
        
        CreateAlerteRequest request = CreateAlerteRequest.newBuilder()
            .setTitre("Alerte Incendie")
            .setDescription("Détection de fumée dans la salle A")
            .setType(TypeAlerte.INCENDIE)
            .setGravite(NiveauGravite.CRITIQUE)
            .setEspaceId(1L)
            .setNomEspace("Salle A")
            .build();
        
        AlerteResponse response = stub.createAlerte(request);
        
        System.out.println("✅ Alerte créée avec l'ID: " + response.getId());
        System.out.println("   Titre: " + response.getTitre());
        System.out.println("   Type: " + response.getType());
        System.out.println("   Gravité: " + response.getGravite());
    }

    // ========== TEST 2 : Lister les alertes ==========
    
    private static void testListAlertes(ManagedChannel channel) {
        System.out.println("\n========== TEST: Lister les alertes ==========");
        
        AlerteServiceGrpc.AlerteServiceBlockingStub stub = AlerteServiceGrpc.newBlockingStub(channel);
        
        ListAlertesRequest request = ListAlertesRequest.newBuilder()
            .setStatut(StatutAlerte.ACTIVE)
            .setLimit(10)
            .build();
        
        ListAlertesResponse response = stub.listAlertes(request);
        
        System.out.println("✅ Nombre d'alertes actives: " + response.getTotal());
        response.getAlertesList().forEach(alerte -> {
            System.out.println("   - [" + alerte.getId() + "] " + alerte.getTitre() + 
                             " (" + alerte.getGravite() + ")");
        });
    }

    // ========== TEST 3 : Stream d'alertes critiques ==========
    
    private static void testStreamAlertesCritiques(ManagedChannel channel) throws InterruptedException {
        System.out.println("\n========== TEST: Stream d'alertes critiques ==========");
        
        AlerteServiceGrpc.AlerteServiceStub asyncStub = AlerteServiceGrpc.newStub(channel);
        
        CountDownLatch latch = new CountDownLatch(1);
        
        StreamAlertesRequest request = StreamAlertesRequest.newBuilder()
            .setGraviteMin(NiveauGravite.CRITIQUE)
            .build();
        
        asyncStub.streamAlertesCritiques(request, new StreamObserver<AlerteResponse>() {
            @Override
            public void onNext(AlerteResponse alerte) {
                System.out.println("🔔 Alerte reçue en streaming: " + alerte.getTitre());
            }
            
            @Override
            public void onError(Throwable t) {
                System.err.println("❌ Erreur: " + t.getMessage());
                latch.countDown();
            }
            
            @Override
            public void onCompleted() {
                System.out.println("✅ Stream terminé");
                latch.countDown();
            }
        });
        
        latch.await(10, TimeUnit.SECONDS);
    }

    // ========== TEST 4 : Créer un incident ==========
    
    private static void testCreateIncident(ManagedChannel channel) {
        System.out.println("\n========== TEST: Créer un incident ==========");
        
        IncidentServiceGrpc.IncidentServiceBlockingStub stub = IncidentServiceGrpc.newBlockingStub(channel);
        
        CreateIncidentRequest request = CreateIncidentRequest.newBuilder()
            .setTitre("Panne de climatisation")
            .setDescription("La climatisation ne fonctionne plus dans le bureau B")
            .setType(TypeIncident.CLIMATISATION)
            .setPriorite(PrioriteIncident.HAUTE)
            .setEspaceId(2L)
            .setRapportePar(1L)
            .build();
        
        IncidentResponse response = stub.createIncident(request);
        
        System.out.println("✅ Incident créé avec l'ID: " + response.getId());
        System.out.println("   Titre: " + response.getTitre());
        System.out.println("   Priorité: " + response.getPriorite());
    }

    // ========== TEST 5 : Batch d'incidents ==========
    
    private static void testBatchIncidents(ManagedChannel channel) throws InterruptedException {
        System.out.println("\n========== TEST: Création en masse d'incidents ==========");
        
        IncidentServiceGrpc.IncidentServiceStub asyncStub = IncidentServiceGrpc.newStub(channel);
        
        CountDownLatch latch = new CountDownLatch(1);
        
        StreamObserver<CreateIncidentRequest> requestObserver = asyncStub.reportIncidentsEnMasse(
            new StreamObserver<BatchIncidentResponse>() {
                @Override
                public void onNext(BatchIncidentResponse response) {
                    System.out.println("✅ " + response.getNombreCreees() + " incidents créés");
                    System.out.println("   IDs: " + response.getIncidentIdsList());
                }
                
                @Override
                public void onError(Throwable t) {
                    System.err.println("❌ Erreur: " + t.getMessage());
                    latch.countDown();
                }
                
                @Override
                public void onCompleted() {
                    System.out.println("✅ Batch terminé");
                    latch.countDown();
                }
            }
        );
        
        // Envoyer plusieurs incidents
        for (int i = 1; i <= 3; i++) {
            CreateIncidentRequest request = CreateIncidentRequest.newBuilder()
                .setTitre("Incident #" + i)
                .setDescription("Description de l'incident " + i)
                .setType(TypeIncident.TECHNIQUE)
                .setPriorite(PrioriteIncident.MOYENNE)
                .setEspaceId((long) i)
                .setRapportePar(1L)
                .build();
            
            requestObserver.onNext(request);
            Thread.sleep(100);
        }
        
        requestObserver.onCompleted();
        latch.await(5, TimeUnit.SECONDS);
    }

    // ========== TEST 6 : Statistiques ==========
    
    private static void testStatistiques(ManagedChannel channel) {
        System.out.println("\n========== TEST: Statistiques des alertes ==========");
        
        AlerteServiceGrpc.AlerteServiceBlockingStub stub = AlerteServiceGrpc.newBlockingStub(channel);
        
        // Utilisation correcte de la classe Empty de Protobuf
        Empty request = Empty.newBuilder().build();
        StatistiquesAlertesResponse response = stub.getStatistiquesAlertes(request);
        
        System.out.println("✅ Statistiques:");
        System.out.println("   Total alertes: " + response.getTotalAlertes());
        System.out.println("   Alertes actives: " + response.getAlertesActives());
        System.out.println("   Alertes critiques: " + response.getAlertesCritiques());
        System.out.println("   Alertes résolues: " + response.getAlertesResolues());
        
        System.out.println("\n   Par type:");
        response.getAlertesParTypeMap().forEach((type, count) -> {
            System.out.println("     - " + type + ": " + count);
        });
        
        System.out.println("\n   Par gravité:");
        response.getAlertesParGraviteMap().forEach((gravite, count) -> {
            System.out.println("     - " + gravite + ": " + count);
        });
    }
}