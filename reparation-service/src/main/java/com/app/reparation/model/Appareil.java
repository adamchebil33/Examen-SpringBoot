package com.app.reparation.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Informations récupérées depuis appareil-service (ce n'est pas une entité).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Appareil {
    private int id;
    private String type;
    private String marque;
    private String modele;
    private String numeroSerie;
    private int clientId;
    private String nomClient;
    private String emailClient;
}
