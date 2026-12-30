package com.app.appareil.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Données d'un appareil échangées avec les clients de l'API.
 * Le client et les accessoires sont résumés au lieu d'exposer les entités complètes.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AppareilDTO {
    private int id;
    private String type;
    private String marque;
    private String modele;
    private String numeroSerie;
    private int clientId;
    private String nomClient;
    private String emailClient;
    private List<String> accessoires;
}
