package com.app.appareil.mapper;

import com.app.appareil.dto.AppareilDTO;
import com.app.appareil.entities.Accessoire;
import com.app.appareil.entities.Appareil;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Conversion entre l'entité Appareil et AppareilDTO.
 */
@Component
public class AppareilMapper {

    // le client est affecté par le service et la liste des accessoires reste vide
    public Appareil toEntity(AppareilDTO dto) {
        Appareil appareil = new Appareil();
        appareil.setType(dto.getType());
        appareil.setMarque(dto.getMarque());
        appareil.setModele(dto.getModele());
        appareil.setNumeroSerie(dto.getNumeroSerie());
        return appareil;
    }

    public AppareilDTO toDTO(Appareil appareil) {
        AppareilDTO dto = new AppareilDTO();
        dto.setId(appareil.getId());
        dto.setType(appareil.getType());
        dto.setMarque(appareil.getMarque());
        dto.setModele(appareil.getModele());
        dto.setNumeroSerie(appareil.getNumeroSerie());
        dto.setClientId(appareil.getClient().getId());
        dto.setNomClient(appareil.getClient().getNom() + " " + appareil.getClient().getPrenom());
        dto.setEmailClient(appareil.getClient().getEmail());
        // on ne garde que le nom de chaque accessoire
        dto.setAccessoires(appareil.getAccessoires().stream().map(Accessoire::getNom).toList());
        return dto;
    }

    public List<AppareilDTO> toDTOList(List<Appareil> appareils) {
        return appareils.stream().map(this::toDTO).toList();
    }
}
