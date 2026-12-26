package com.app.reparation.entities;

import com.app.reparation.model.Appareil;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Réparation d'un appareil déposé à l'atelier.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Reparation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String description;
    @Column(nullable = false)
    private String etat; // EN_COURS ou TERMINEE
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", shape = JsonFormat.Shape.STRING)
    @Column(nullable = false)
    private LocalDateTime dateDepot;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", shape = JsonFormat.Shape.STRING)
    private LocalDateTime dateFin;
    private double coutTotal; // pièces + main d'oeuvre, calculé à la fin de la réparation

    // l'appareil se trouve dans la BD de appareil-service : on ne garde que son id
    private int appareilId;

    // détail de l'appareil récupéré avec OpenFeign, non représenté dans la table
    @Transient
    private Appareil appareil;
}
