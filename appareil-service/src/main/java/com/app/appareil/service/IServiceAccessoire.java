package com.app.appareil.service;

import com.app.appareil.entities.Accessoire;

import java.util.List;

public interface IServiceAccessoire {
    Accessoire addAccessoire(Accessoire accessoire);
    List<Accessoire> getAllAccessoires();
    Accessoire getAccessoireByNom(String nom);
}
