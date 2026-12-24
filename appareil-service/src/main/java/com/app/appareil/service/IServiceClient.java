package com.app.appareil.service;

import com.app.appareil.entities.Client;

import java.util.List;

public interface IServiceClient {
    Client addClient(Client client);
    List<Client> getAllClients();
    Client getClientById(int id);
    Client getClientByTel(String tel);
}
