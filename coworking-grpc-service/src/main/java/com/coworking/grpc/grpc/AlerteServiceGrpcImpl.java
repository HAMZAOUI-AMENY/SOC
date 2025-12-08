package com.coworking.grpc.grpc;

import com.coworking.grpc.model.Alerte;
import com.coworking.grpc.model.NiveauGravite;
import com.coworking.grpc.model.StatutAlerte;
import com.coworking.grpc.model.TypeAlerte;
import com.coworking.grpc.proto.*;
import com.coworking.grpc.service.AlerteService;
import com.google.protobuf.Timestamp;
import com.google.protobuf.Empty; // Import correct pour Empty
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@GrpcService
public class AlerteServiceGrpcImpl extends AlerteServiceGrpc.AlerteServiceImplBase {

    @Autowired
    private AlerteService alerteService;

    // ========== UNARY RPC : Créer une alerte ==========
    
    @Override
    public void createAlerte(CreateAlerteRequest request, StreamObserver<AlerteResponse> responseObserver) {
        try {
            Alerte alerte = alerteService.creerAlerte(
                request.getTitre(),
                request.getDescription(),
                convertTypeAlerte(request.getType()),
                convertNiveauGravite(request.getGravite()),
                request.getEspaceId(),
                request.getNomEspace()
            );
            
            AlerteResponse response = convertToAlerteResponse(alerte);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Récupérer une alerte ==========
    
    @Override
    public void getAlerte(GetAlerteRequest request, StreamObserver<AlerteResponse> responseObserver) {
        try {
            Optional<Alerte> alerte = alerteService.getAlerteById(request.getId());
            
            if (alerte.isPresent()) {
                AlerteResponse response = convertToAlerteResponse(alerte.get());
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                    new RuntimeException("Alerte non trouvée avec l'ID: " + request.getId())
                );
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Lister les alertes ==========
    
    @Override
    public void listAlertes(ListAlertesRequest request, StreamObserver<ListAlertesResponse> responseObserver) {
        try {
            List<Alerte> alertes;
            
            // Correction utilisant les nouvelles méthodes utilitaires privées
            if (hasStatut(request)) {
                alertes = alerteService.getAlertesByStatut(
                    convertStatutAlerte(request.getStatut())
                );
            } else if (hasGravite(request)) {
                alertes = alerteService.getAlertesByGravite(
                    convertNiveauGravite(request.getGravite())
                );
            } else {
                alertes = alerteService.getAllAlertes();
            }
            
            // Appliquer la limite si spécifiée
            if (request.getLimit() > 0) {
                alertes = alertes.stream().limit(request.getLimit()).toList();
            }
            
            ListAlertesResponse.Builder builder = ListAlertesResponse.newBuilder();
            builder.setTotal(alertes.size());
            
            alertes.forEach(alerte -> {
                builder.addAlertes(convertToAlerteResponse(alerte));
            });
            
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Résoudre une alerte ==========
    
    @Override
    public void resolveAlerte(ResolveAlerteRequest request, StreamObserver<AlerteResponse> responseObserver) {
        try {
            Optional<Alerte> alerte = alerteService.resolveAlerte(
                request.getId(),
                request.getCommentaireResolution()
            );
            
            if (alerte.isPresent()) {
                AlerteResponse response = convertToAlerteResponse(alerte.get());
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                    new RuntimeException("Alerte non trouvée avec l'ID: " + request.getId())
                );
            }
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Alertes par espace ==========
    
    @Override
    public void getAlertesByEspace(GetAlertesByEspaceRequest request, StreamObserver<ListAlertesResponse> responseObserver) {
        try {
            List<Alerte> alertes = alerteService.getAlertesByEspace(request.getEspaceId());
            
            ListAlertesResponse.Builder builder = ListAlertesResponse.newBuilder();
            builder.setTotal(alertes.size());
            
            alertes.forEach(alerte -> {
                builder.addAlertes(convertToAlerteResponse(alerte));
            });
            
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== SERVER STREAMING RPC : Stream d'alertes critiques ==========
    
    @Override
    public void streamAlertesCritiques(StreamAlertesRequest request, StreamObserver<AlerteResponse> responseObserver) {
        try {
            // Récupérer les alertes critiques actives
            List<Alerte> alertes = alerteService.getAlertesCritiquesActives();
            
            // Envoyer chaque alerte avec un délai (simulation temps réel)
            for (Alerte alerte : alertes) {
                AlerteResponse response = convertToAlerteResponse(alerte);
                responseObserver.onNext(response);
                
                // Pause de 500ms entre chaque alerte
                TimeUnit.MILLISECONDS.sleep(500);
            }
            
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== UNARY RPC : Statistiques ==========
    
    @Override
    public void getStatistiquesAlertes(Empty request, StreamObserver<StatistiquesAlertesResponse> responseObserver) {
        try {
            Map<String, Object> stats = alerteService.getStatistiques();
            
            StatistiquesAlertesResponse.Builder builder = StatistiquesAlertesResponse.newBuilder();
            builder.setTotalAlertes(((Long) stats.get("totalAlertes")).intValue());
            builder.setAlertesActives(((Long) stats.get("alertesActives")).intValue());
            builder.setAlertesResolues(((Long) stats.get("alertesResolues")).intValue());
            builder.setAlertesCritiques(((Long) stats.get("alertesCritiques")).intValue());
            
            // Ajouter les statistiques par type
            @SuppressWarnings("unchecked")
            Map<String, Long> parType = (Map<String, Long>) stats.get("alertesParType");
            parType.forEach((type, count) -> {
                builder.putAlertesParType(type, count.intValue());
            });
            
            // Ajouter les statistiques par gravité
            @SuppressWarnings("unchecked")
            Map<String, Long> parGravite = (Map<String, Long>) stats.get("alertesParGravite");
            parGravite.forEach((gravite, count) -> {
                builder.putAlertesParGravite(gravite, count.intValue());
            });
            
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    // ========== MÉTHODES UTILITAIRES POUR LISTALERTESREQUEST ==========
    
    /**
     * Simule la méthode hasStatut pour ListAlertesRequest.
     * En Proto3, un champ enum est considéré comme défini si sa valeur n'est pas 0 (UNSPECIFIED).
     */
    private boolean hasStatut(ListAlertesRequest request) {
        return request.getStatutValue() != 0;
    }

    /**
     * Simule la méthode hasGravite pour ListAlertesRequest.
     * En Proto3, un champ enum est considéré comme défini si sa valeur n'est pas 0 (UNSPECIFIED).
     */
    private boolean hasGravite(ListAlertesRequest request) {
        return request.getGraviteValue() != 0;
    }

    // ========== MÉTHODES DE CONVERSION ==========
    
    private AlerteResponse convertToAlerteResponse(Alerte alerte) {
        AlerteResponse.Builder builder = AlerteResponse.newBuilder()
            .setId(alerte.getId())
            .setTitre(alerte.getTitre())
            .setDescription(alerte.getDescription() != null ? alerte.getDescription() : "")
            .setType(convertTypeAlerteToProto(alerte.getType()))
            .setGravite(convertNiveauGraviteToProto(alerte.getGravite()))
            .setStatut(convertStatutAlerteToProto(alerte.getStatut()))
            .setEspaceId(alerte.getEspaceId() != null ? alerte.getEspaceId() : 0L) // Utilisation de 0L pour Long
            .setNomEspace(alerte.getNomEspace() != null ? alerte.getNomEspace() : "")
            .setDateCreation(convertToTimestamp(alerte.getDateCreation()));
        
        if (alerte.getDateResolution() != null) {
            builder.setDateResolution(convertToTimestamp(alerte.getDateResolution()));
        }
        
        return builder.build();
    }
    
    private Timestamp convertToTimestamp(java.time.LocalDateTime dateTime) {
        long seconds = dateTime.toEpochSecond(ZoneOffset.UTC);
        int nanos = dateTime.getNano();
        return Timestamp.newBuilder().setSeconds(seconds).setNanos(nanos).build();
    }
    
    private TypeAlerte convertTypeAlerte(com.coworking.grpc.proto.TypeAlerte protoType) {
        return TypeAlerte.valueOf(protoType.name());
    }
    
    private com.coworking.grpc.proto.TypeAlerte convertTypeAlerteToProto(TypeAlerte type) {
        return com.coworking.grpc.proto.TypeAlerte.valueOf(type.name());
    }
    private NiveauGravite convertNiveauGravite(com.coworking.grpc.proto.NiveauGravite protoGravite) {
        return NiveauGravite.valueOf(protoGravite.name());
    }

    private com.coworking.grpc.proto.NiveauGravite convertNiveauGraviteToProto(NiveauGravite gravite) {
        return com.coworking.grpc.proto.NiveauGravite.valueOf(gravite.name());
    }

    private StatutAlerte convertStatutAlerte(com.coworking.grpc.proto.StatutAlerte protoStatut) {
        return StatutAlerte.valueOf(protoStatut.name());
    }

    private com.coworking.grpc.proto.StatutAlerte convertStatutAlerteToProto(StatutAlerte statut) {
        return com.coworking.grpc.proto.StatutAlerte.valueOf(statut.name());
    }
}