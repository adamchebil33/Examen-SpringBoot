package com.app.security.controller;

import com.app.security.entities.AppRole;
import com.app.security.entities.AppUser;
import com.app.security.service.IServiceAuthentication;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Inscription (ouverte à tous) et gestion des rôles (réservée à ADMIN).
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/registration/")
public class AuthenticationController {

    private final IServiceAuthentication iServiceAuthentication;

    @PostMapping("appuser")
    public ResponseEntity<Object> addUser(@RequestBody AppUser appUser) {
        AppUser appUser1 = iServiceAuthentication.createAppUser(appUser);
        if (appUser1 != null)
            return new ResponseEntity<>(appUser1, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Le username " + appUser.getUsername() + " existe déjà", HttpStatus.NOT_ACCEPTABLE);
    }

    @PostMapping("approle")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<Object> addRole(@RequestBody AppRole appRole) {
        AppRole appRole1 = iServiceAuthentication.createAppRole(appRole);
        if (appRole1 != null)
            return new ResponseEntity<>(appRole1, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Le rôle " + appRole.getRole() + " existe déjà", HttpStatus.NOT_ACCEPTABLE);
    }

    @PostMapping("roletouser")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<String> addRoleToUser(@RequestParam String username, @RequestParam String role) {
        if (iServiceAuthentication.addRoleToUser(username, role))
            return new ResponseEntity<>("Rôle " + role + " affecté à " + username, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Utilisateur ou rôle inexistant, ou rôle déjà affecté", HttpStatus.NOT_ACCEPTABLE);
    }
}
