package com.app.piece.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Historique du stock : chaque entrée ou sortie d'une pièce est enregistrée.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class MouvementStock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String type; // ENTREE ou SORTIE
    private int quantite;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", shape = JsonFormat.Shape.STRING)
    @Column(nullable = false)
    private LocalDateTime dateMouvement;

    // une pièce possède plusieurs mouvements
    @ManyToOne
    @JoinColumn(nullable = false)
    private Piece piece;
}
