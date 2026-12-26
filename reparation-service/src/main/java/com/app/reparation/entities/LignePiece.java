package com.app.reparation.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pièce de rechange utilisée dans une réparation.
 * Le nom et le prix sont copiés au moment de l'utilisation :
 * si le prix change plus tard dans piece-service, le coût des anciennes réparations reste correct.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class LignePiece {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int pieceId; // id de la pièce dans piece-service
    @Column(nullable = false)
    private String nomPiece;
    private double prixUnitaire;
    private int quantite;

    // une réparation peut utiliser plusieurs pièces
    @ManyToOne
    @JoinColumn(nullable = false)
    private Reparation reparation;
}
