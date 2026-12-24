package com.app.appareil.service;

import com.app.appareil.entities.Client;
import com.app.appareil.repository.ClientRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ServiceClient implements IServiceClient {

    private final ClientRepository clientRepository;

    // retourne null si le numéro de téléphone est déjà utilisé
    @Override
    public Client addClient(Client client) {
        if (clientRepository.findByTel(client.getTel()).isPresent())
            return null;
        client.setId(0); // l'id est généré par la BD : un ajout ne doit pas modifier un client existant
        return clientRepository.save(client);
    }

    @Override
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Override
    public Client getClientById(int id) {
        return clientRepository.findById(id).orElse(null);
    }

    @Override
    public Client getClientByTel(String tel) {
        return clientRepository.findByTel(tel).orElse(null);
    }
}
