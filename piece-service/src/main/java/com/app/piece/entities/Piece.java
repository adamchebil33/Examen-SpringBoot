package com.app.piece.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pièce de rechange utilisée dans les réparations.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Piece {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true, nullable = false)
    private String reference;
    @Column(nullable = false)
    private String nom;
    private double prix;
    private int quantiteStock;
}
