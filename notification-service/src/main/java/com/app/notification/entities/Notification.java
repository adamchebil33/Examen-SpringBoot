package com.app.notification.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Notification destinée à un client quand la réparation de son appareil est terminée.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int reparationId; // id de la réparation dans reparation-service
    private int clientId; // id du client dans appareil-service
    private String emailClient; // permet au client connecté de retrouver ses notifications
    @Column(nullable = false)
    private String message;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", shape = JsonFormat.Shape.STRING)
    @Column(nullable = false)
    private LocalDateTime dateNotification;
    private boolean lue;
}
