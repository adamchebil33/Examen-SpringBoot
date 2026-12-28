package com.app.security.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Données reçues à l'inscription. L'id et les rôles n'y figurent pas :
 * un visiteur ne peut donc pas s'attribuer lui-même le rôle ADMIN.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SignUpDTO {
    private String username;
    private String password;
    private String email;
}
