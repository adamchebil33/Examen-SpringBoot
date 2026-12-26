package com.app.reparation.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Informations récupérées depuis piece-service (ce n'est pas une entité).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Piece {
    private int id;
    private String nom;
    private double prix;
}
