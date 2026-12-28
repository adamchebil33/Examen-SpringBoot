package com.app.security.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Utilisateur de l'application. Le mot de passe est enregistré chiffré avec BCrypt.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private String email;

    // un utilisateur peut avoir plusieurs rôles
    @ManyToMany
    private List<AppRole> roles = new ArrayList<>();
}
