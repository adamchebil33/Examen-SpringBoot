package com.app.appareil.service;

import com.app.appareil.dto.AppareilDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IServiceAppareil {
    AppareilDTO addAppareil(AppareilDTO dto);
    Page<AppareilDTO> getAllAppareils(int page, int size);
    AppareilDTO getAppareilById(int id);
    AppareilDTO addAccessoireToAppareil(int appareilId, int accessoireId);
    List<AppareilDTO> getAppareilsByClient(int clientId);
    List<AppareilDTO> getAppareilsByEmailClient(String email);
    List<AppareilDTO> getAppareilsByAccessoire(String nom);
}
