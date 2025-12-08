package com.coworking.grpc.grpc;

import com.coworking.grpc.model.*;
import com.coworking.grpc.model.PrioriteIncident;
import com.coworking.grpc.model.StatutIncident;
import com.coworking.grpc.model.TypeIncident;
import com.coworking.grpc.proto.*;
import com.coworking.grpc.service.IncidentService;
import com.google.protobuf.Timestamp;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@GrpcService
public class IncidentServiceGrpcImpl extends IncidentServiceGrpc.IncidentServiceImplBase {

    @Autowired
    private IncidentService incidentService;

    // Map pour gérer les trackers d'incidents (pour bidirectional streaming)
    private final ConcurrentHashMap<Long, List<StreamObserver<IncidentResponse>>> incidentTrackers = new ConcurrentHashMap<>();

    // ========== UNARY RPC : Créer un incident ==========
    
    @Override
    public void createIncident(CreateIncidentRequest request, StreamObserver<IncidentResponse> responseObserver) {
        try {
            Incident incident = incidentService.creerIncident(
                request.getTitre(),
                request.getDescription(),
                convertTypeIncident(request.getType()),
                convertPrioriteIncident(request.getPriorite()),
                request.getEspaceId(),
                request.getRapportePar()
            );
            
            IncidentResponse response = convertToIncidentResponse(incident);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Récupérer un incident ==========
    
    @Override
    public void getIncident(GetIncidentRequest request, StreamObserver<IncidentResponse> responseObserver) {
        try {
            Optional<Incident> incident = incidentService.getIncidentById(request.getId());
            
            if (incident.isPresent()) {
                IncidentResponse response = convertToIncidentResponse(incident.get());
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                    new RuntimeException("Incident non trouvé avec l'ID: " + request.getId())
                );
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Lister les incidents ==========
    
    @Override
    public void listIncidents(ListIncidentsRequest request, StreamObserver<ListIncidentsResponse> responseObserver) {
        try {
            List<Incident> incidents;
            
            // CORRECTION: Remplacement de request.hasStatut() par hasStatut(request)
            if (hasStatut(request)) {
                incidents = incidentService.getIncidentsByStatut(
                    convertStatutIncident(request.getStatut())
                );
            // CORRECTION: Remplacement de request.hasPriorite() par hasPriorite(request)
            } else if (hasPriorite(request)) {
                incidents = incidentService.getIncidentsByPriorite(
                    convertPrioriteIncident(request.getPriorite())
                );
            } else {
                incidents = incidentService.getAllIncidents();
            }
            
            // Appliquer la limite si spécifiée
            if (request.getLimit() > 0) {
                incidents = incidents.stream().limit(request.getLimit()).toList();
            }
            
            ListIncidentsResponse.Builder builder = ListIncidentsResponse.newBuilder();
            builder.setTotal(incidents.size());
            
            incidents.forEach(incident -> {
                builder.addIncidents(convertToIncidentResponse(incident));
            });
            
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Mettre à jour le statut ==========
    
    @Override
    public void updateStatutIncident(UpdateStatutIncidentRequest request, StreamObserver<IncidentResponse> responseObserver) {
        try {
            Optional<Incident> incident = incidentService.updateStatut(
                request.getId(),
                convertStatutIncident(request.getNouveauStatut()),
                request.getCommentaire()
            );
            
            if (incident.isPresent()) {
                IncidentResponse response = convertToIncidentResponse(incident.get());
                responseObserver.onNext(response);
                responseObserver.onCompleted();
                
                // Notifier les trackers (pour le bidirectional streaming)
                notifyTrackers(incident.get());
                
            } else {
                responseObserver.onError(
                    new RuntimeException("Incident non trouvé avec l'ID: " + request.getId())
                );
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Résoudre un incident ==========
    
    @Override
    public void resolveIncident(ResolveIncidentRequest request, StreamObserver<IncidentResponse> responseObserver) {
        try {
            Optional<Incident> incident = incidentService.resolveIncident(
                request.getId(),
                request.getSolution()
            );
            
            if (incident.isPresent()) {
                IncidentResponse response = convertToIncidentResponse(incident.get());
                responseObserver.onNext(response);
                responseObserver.onCompleted();
                
                // Notifier les trackers
                notifyTrackers(incident.get());
                
            } else {
                responseObserver.onError(
                    new RuntimeException("Incident non trouvé avec l'ID: " + request.getId())
                );
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== CLIENT STREAMING RPC : Reporter plusieurs incidents en masse ==========
    
    @Override
    public StreamObserver<CreateIncidentRequest> reportIncidentsEnMasse(
            StreamObserver<BatchIncidentResponse> responseObserver) {
        
        return new StreamObserver<CreateIncidentRequest>() {
            private final List<Incident> incidents = new ArrayList<>();
            
            @Override
            public void onNext(CreateIncidentRequest request) {
                try {
                    // Créer l'incident
                    Incident incident = incidentService.creerIncident(
                        request.getTitre(),
                        request.getDescription(),
                        convertTypeIncident(request.getType()),
                        convertPrioriteIncident(request.getPriorite()),
                        request.getEspaceId(),
                        request.getRapportePar()
                    );
                    incidents.add(incident);
                    
                } catch (Exception e) {
                    responseObserver.onError(e);
                }
            }
            
            @Override
            public void onError(Throwable t) {
                responseObserver.onError(t);
            }
            
            @Override
            public void onCompleted() {
                // Construire la réponse avec tous les incidents créés
                BatchIncidentResponse.Builder builder = BatchIncidentResponse.newBuilder();
                builder.setNombreCreees(incidents.size());
                
                incidents.forEach(incident -> {
                    builder.addIncidentIds(incident.getId());
                });
                
                responseObserver.onNext(builder.build());
                responseObserver.onCompleted();
            }
        };
    }

    // ========== BIDIRECTIONAL STREAMING RPC : Suivi en temps réel des incidents ==========
    
    @Override
    public StreamObserver<TrackIncidentRequest> trackIncidents(
            StreamObserver<IncidentResponse> responseObserver) {
        
        return new StreamObserver<TrackIncidentRequest>() {
            
            @Override
            public void onNext(TrackIncidentRequest request) {
                try {
                    Long incidentId = request.getIncidentId();
                    
                    // Ajouter l'observateur à la liste des trackers
                    incidentTrackers.computeIfAbsent(incidentId, k -> new ArrayList<>())
                        .add(responseObserver);
                    
                    // Envoyer l'état actuel de l'incident
                    Optional<Incident> incident = incidentService.getIncidentById(incidentId);
                    if (incident.isPresent()) {
                        IncidentResponse response = convertToIncidentResponse(incident.get());
                        responseObserver.onNext(response);
                    }
                    
                } catch (Exception e) {
                    responseObserver.onError(e);
                }
            }
            
            @Override
            public void onError(Throwable t) {
                // Retirer l'observateur de tous les trackers
                removeObserverFromAllTrackers(responseObserver);
            }
            
            @Override
            public void onCompleted() {
                // Retirer l'observateur de tous les trackers
                removeObserverFromAllTrackers(responseObserver);
                responseObserver.onCompleted();
            }
        };
    }

    // ========== MÉTHODES UTILITAIRES POUR LISTINCIDENTSREQUEST ==========
    
    /**
     * Simule la méthode hasStatut pour ListIncidentsRequest.
     * En Proto3, un champ enum est considéré comme défini si sa valeur n'est pas 0 (UNSPECIFIED).
     */
    private boolean hasStatut(ListIncidentsRequest request) {
        return request.getStatutValue() != 0;
    }

    /**
     * Simule la méthode hasPriorite pour ListIncidentsRequest.
     * En Proto3, un champ enum est considéré comme défini si sa valeur n'est pas 0 (UNSPECIFIED).
     */
    private boolean hasPriorite(ListIncidentsRequest request) {
        return request.getPrioriteValue() != 0;
    }

    // ========== MÉTHODES UTILITAIRES DE TRACKING ET CONVERSION ==========
    
    /**
     * Notifier tous les trackers d'un incident
     */
    private void notifyTrackers(Incident incident) {
        List<StreamObserver<IncidentResponse>> observers = incidentTrackers.get(incident.getId());
        if (observers != null) {
            IncidentResponse response = convertToIncidentResponse(incident);
            
            // Créer une copie pour éviter ConcurrentModificationException
            List<StreamObserver<IncidentResponse>> observersCopy = new ArrayList<>(observers);
            
            for (StreamObserver<IncidentResponse> observer : observersCopy) {
                try {
                    observer.onNext(response);
                } catch (Exception e) {
                    // Retirer les observateurs en erreur
                    observers.remove(observer);
                }
            }
        }
    }
    
    /**
     * Retirer un observateur de tous les trackers
     */
    private void removeObserverFromAllTrackers(StreamObserver<IncidentResponse> observer) {
        incidentTrackers.values().forEach(list -> list.remove(observer));
    }

    // ========== MÉTHODES DE CONVERSION ==========
    
    private IncidentResponse convertToIncidentResponse(Incident incident) {
        IncidentResponse.Builder builder = IncidentResponse.newBuilder()
            .setId(incident.getId())
            .setTitre(incident.getTitre())
            .setDescription(incident.getDescription() != null ? incident.getDescription() : "")
            .setType(convertTypeIncidentToProto(incident.getType()))
            .setPriorite(convertPrioriteIncidentToProto(incident.getPriorite()))
            .setStatut(convertStatutIncidentToProto(incident.getStatut()))
            .setEspaceId(incident.getEspaceId() != null ? incident.getEspaceId() : 0L) // Correction: utiliser 0L pour Long
            .setRapportePar(incident.getRapportePar() != null ? incident.getRapportePar() : 0L) // Correction: utiliser 0L pour Long
            .setDateCreation(convertToTimestamp(incident.getDateCreation()));
        
        if (incident.getDateResolution() != null) {
            builder.setDateResolution(convertToTimestamp(incident.getDateResolution()));
        }
        
        if (incident.getCommentaireResolution() != null) {
            builder.setCommentaireResolution(incident.getCommentaireResolution());
        }
        
        return builder.build();
    }
    
    private Timestamp convertToTimestamp(java.time.LocalDateTime dateTime) {
        long seconds = dateTime.toEpochSecond(ZoneOffset.UTC);
        int nanos = dateTime.getNano();
        return Timestamp.newBuilder().setSeconds(seconds).setNanos(nanos).build();
    }
    
    private TypeIncident convertTypeIncident(com.coworking.grpc.proto.TypeIncident protoType) {
        return TypeIncident.valueOf(protoType.name());
    }
    
    private com.coworking.grpc.proto.TypeIncident convertTypeIncidentToProto(TypeIncident type) {
        return com.coworking.grpc.proto.TypeIncident.valueOf(type.name());
    }
    
    private PrioriteIncident convertPrioriteIncident(com.coworking.grpc.proto.PrioriteIncident protoPriorite) {
        return PrioriteIncident.valueOf(protoPriorite.name());
    }
    
    private com.coworking.grpc.proto.PrioriteIncident convertPrioriteIncidentToProto(PrioriteIncident priorite) {
        return com.coworking.grpc.proto.PrioriteIncident.valueOf(priorite.name());
    }
    
    private StatutIncident convertStatutIncident(com.coworking.grpc.proto.StatutIncident protoStatut) {
        return StatutIncident.valueOf(protoStatut.name());
    }
    
    private com.coworking.grpc.proto.StatutIncident convertStatutIncidentToProto(StatutIncident statut) {
        return com.coworking.grpc.proto.StatutIncident.valueOf(statut.name());
    }
}