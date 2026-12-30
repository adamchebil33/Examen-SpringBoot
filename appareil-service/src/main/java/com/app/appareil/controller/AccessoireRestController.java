package com.app.appareil.controller;

import com.app.appareil.entities.Accessoire;
import com.app.appareil.service.IServiceAccessoire;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accessoire/")
@AllArgsConstructor
public class AccessoireRestController {

    private final IServiceAccessoire iServiceAccessoire;

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public List<Accessoire> all() {
        return iServiceAccessoire.getAllAccessoires();
    }

    @PostMapping("add")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> add(@RequestBody Accessoire accessoire) {
        Accessoire a = iServiceAccessoire.addAccessoire(accessoire);
        if (a != null)
            return new ResponseEntity<>(a, HttpStatus.CREATED);
        else
            return new ResponseEntity<>("Cet accessoire existe déjà", HttpStatus.CONFLICT);
    }

    @GetMapping("find")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> getByNom(@RequestParam String nom) {
        Accessoire a = iServiceAccessoire.getAccessoireByNom(nom);
        if (a != null)
            return new ResponseEntity<>(a, HttpStatus.OK);
        else
            return new ResponseEntity<>("Accessoire introuvable", HttpStatus.NOT_FOUND);
    }
}
