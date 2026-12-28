package com.app.security.repository;

import com.app.security.entities.AppUser;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {
    // les rôles sont chargés dans la même requête que l'utilisateur
    @EntityGraph(attributePaths = {"roles"})
    Optional<AppUser> findByUsername(String username);
}
