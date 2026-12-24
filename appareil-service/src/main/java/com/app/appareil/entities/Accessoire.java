package com.app.appareil.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Accessoire déposé avec un appareil (chargeur, housse, ...).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Accessoire {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true, nullable = false)
    private String nom;
}
