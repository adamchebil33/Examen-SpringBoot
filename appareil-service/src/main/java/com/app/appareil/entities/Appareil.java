package com.app.appareil.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Appareil {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private String marque;
    @Column(nullable = false)
    private String modele;
    @Column(unique = true, nullable = false)
    private String numeroSerie;

    // un client peut déposer plusieurs appareils
    @ManyToOne
    @JoinColumn(nullable = false)
    private Client client;

    // BatchSize évite le problème N+1 : les accessoires de 20 appareils sont chargés en une seule requête
    @ManyToMany
    @BatchSize(size = 20)
    private List<Accessoire> accessoires = new ArrayList<>();
}
