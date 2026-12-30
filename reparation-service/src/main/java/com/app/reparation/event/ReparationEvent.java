package com.app.reparation.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Message envoyé à RabbitMQ quand une réparation est terminée.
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
