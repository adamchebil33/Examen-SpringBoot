package com.app.security.controller;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.stream.Collectors;
import com.app.security.service.IServiceAuthentication;

/**
 * Connexion : vérifie le username et le mot de passe puis génère le JWT.
 */
@RestController
@RequestMapping("/auth/")
@AllArgsConstructor
public class SecurityController {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final IServiceAuthentication iServiceAuthentication;

    // affiche l'utilisateur connecté et ses autorités (SCOPE_ROLE_ADMIN, SCOPE_ROLE_USER)
    @GetMapping("profile")
    public Authentication profile(Authentication authentication) {
        return authentication;
    }

    @PostMapping("login")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connexion réussie, le JWT est retourné",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "Username ou mot de passe incorrect",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (AuthenticationException e) {
            return new ResponseEntity<>("Username ou mot de passe incorrect", HttpStatus.UNAUTHORIZED);
        }

        // contenu (payload) du JWT : les rôles sont placés dans le claim "scope", séparés par un espace
        String scope = authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.joining(" "));
        // l'email permet aux autres microservices de trouver les données du client connecté
        String email = iServiceAuthentication.loadAppUserByUsername(authentication.getName()).getEmail();
        Instant instant = Instant.now();
        JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder()
                .issuedAt(instant)
                .expiresAt(instant.plus(60, ChronoUnit.MINUTES))
                .subject(authentication.getName())
                .claim("scope", scope)
                .claim("email", email)
                .build();

        // signature du JWT avec l'algorithme HS512
        JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS512).build(),
                jwtClaimsSet
        );
        String jwt = jwtEncoder.encode(jwtEncoderParameters).getTokenValue();
        return new ResponseEntity<>(Map.of("access-token", jwt), HttpStatus.OK);
    }
}
