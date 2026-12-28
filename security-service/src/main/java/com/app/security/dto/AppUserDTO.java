package com.app.security.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Données d'un utilisateur retournées par l'API, sans son mot de passe.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AppUserDTO {
    private int id;
    private String username;
    private String email;
    private List<String> roles;
}
