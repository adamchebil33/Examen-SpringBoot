package com.app.notification.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Message reçu de RabbitMQ quand une réparation est terminée (même structure que dans reparation-service).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReparationEvent {
    private int reparationId;
    private int clientId;
    private String nomClient;
    private String emailClient;
    private String appareil; // marque et modèle
    private double coutTotal;
    private LocalDateTime dateFin;
}
