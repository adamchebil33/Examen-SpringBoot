package com.app.appareil.service;

import com.app.appareil.entities.Accessoire;
import com.app.appareil.repository.AccessoireRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ServiceAccessoire implements IServiceAccessoire {

    private final AccessoireRepository accessoireRepository;

    // retourne null si un accessoire porte déjà ce nom
    @Override
    public Accessoire addAccessoire(Accessoire accessoire) {
        if (accessoireRepository.findByNom(accessoire.getNom()).isPresent())
            return null;
        accessoire.setId(0); // l'id est généré par la BD
        return accessoireRepository.save(accessoire);
    }

    @Override
    public List<Accessoire> getAllAccessoires() {
        return accessoireRepository.findAll();
    }

    @Override
    public Accessoire getAccessoireByNom(String nom) {
        return accessoireRepository.findByNom(nom).orElse(null);
    }
}
