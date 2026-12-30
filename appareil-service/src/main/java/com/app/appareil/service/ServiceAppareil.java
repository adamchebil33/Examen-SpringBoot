package com.app.appareil.service;

import com.app.appareil.dto.AppareilDTO;
import com.app.appareil.entities.Accessoire;
import com.app.appareil.entities.Appareil;
import com.app.appareil.entities.Client;
import com.app.appareil.mapper.AppareilMapper;
import com.app.appareil.repository.AccessoireRepository;
import com.app.appareil.repository.AppareilRepository;
import com.app.appareil.repository.ClientRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Logique métier des appareils. Le contrôleur ne manipule que des AppareilDTO.
 */
@Service
@AllArgsConstructor
@Transactional
public class ServiceAppareil implements IServiceAppareil {

    private final AppareilRepository appareilRepository;
    private final ClientRepository clientRepository;
    private final AccessoireRepository accessoireRepository;
    private final AppareilMapper appareilMapper;

    // retourne null si le client n'existe pas ou si le numéro de série est déjà enregistré
    @Override
    public AppareilDTO addAppareil(AppareilDTO dto) {
        Optional<Client> client = clientRepository.findById(dto.getClientId());
        Optional<Appareil> existant = appareilRepository.findByNumeroSerie(dto.getNumeroSerie());
        if (client.isEmpty() || existant.isPresent())
            return null;

        Appareil appareil = appareilMapper.toEntity(dto);
        appareil.setClient(client.get());
        return appareilMapper.toDTO(appareilRepository.save(appareil));
    }

    @Override
    public Page<AppareilDTO> getAllAppareils(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return appareilRepository.findAll(pageable).map(appareilMapper::toDTO);
    }

    @Override
    public AppareilDTO getAppareilById(int id) {
        return appareilRepository.findById(id).map(appareilMapper::toDTO).orElse(null);
    }

    // retourne null si l'appareil ou l'accessoire n'existe pas, ou si l'accessoire est déjà associé
    @Override
    public AppareilDTO addAccessoireToAppareil(int appareilId, int accessoireId) {
        Optional<Appareil> appareil = appareilRepository.findById(appareilId);
        Optional<Accessoire> accessoire = accessoireRepository.findById(accessoireId);
        if (appareil.isEmpty() || accessoire.isEmpty()
                || appareil.get().getAccessoires().contains(accessoire.get()))
            return null;

        appareil.get().getAccessoires().add(accessoire.get());
        return appareilMapper.toDTO(appareilRepository.save(appareil.get()));
    }

    @Override
    public List<AppareilDTO> getAppareilsByClient(int clientId) {
        return appareilMapper.toDTOList(appareilRepository.findAllByClient(clientId));
    }

    @Override
    public List<AppareilDTO> getAppareilsByEmailClient(String email) {
        return appareilMapper.toDTOList(appareilRepository.findAllByClientEmail(email));
    }

    // retourne null si l'accessoire n'existe pas dans la BD
    @Override
    public List<AppareilDTO> getAppareilsByAccessoire(String nom) {
        if (accessoireRepository.findByNom(nom).isEmpty())
            return null;
        return appareilMapper.toDTOList(appareilRepository.findAllByAccessoiresNom(nom));
    }
}
