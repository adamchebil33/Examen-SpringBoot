package com.app.security.controller;

import com.app.security.dto.AppUserDTO;
import com.app.security.dto.SignUpDTO;
import com.app.security.entities.AppRole;
import com.app.security.service.IServiceAuthentication;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Inscription (ouverte à tous) et gestion des rôles (réservée à ADMIN).
 */
@RestController
@RequestMapping("/registration/")
@AllArgsConstructor
public class AuthenticationController {

    private final IServiceAuthentication iServiceAuthentication;

    @PostMapping("appuser")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Utilisateur inscrit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AppUserDTO.class))),
            @ApiResponse(responseCode = "409", description = "Utilisateur non inscrit",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> addUser(@RequestBody SignUpDTO dto) {
        AppUserDTO appUser = iServiceAuthentication.createAppUser(dto);
        if (appUser != null)
            return new ResponseEntity<>(appUser, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Username déjà utilisé ou donnée manquante", HttpStatus.CONFLICT);
    }

    @PostMapping("approle")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> addRole(@RequestParam String role) {
        AppRole appRole = iServiceAuthentication.createAppRole(role);
        if (appRole != null)
            return new ResponseEntity<>(appRole, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Le rôle " + role + " existe déjà", HttpStatus.CONFLICT);
    }

    @PostMapping("roletouser")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<String> addRoleToUser(@RequestParam String username, @RequestParam String role) {
        if (iServiceAuthentication.addRoleToUser(username, role))
            return new ResponseEntity<>("Rôle " + role + " affecté à " + username, HttpStatus.OK);
        else
            return new ResponseEntity<>("Utilisateur ou rôle inexistant, ou rôle déjà affecté", HttpStatus.CONFLICT);
    }
}
