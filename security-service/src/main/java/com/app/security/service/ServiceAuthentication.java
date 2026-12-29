package com.app.security.service;

import com.app.security.entities.AppRole;
import com.app.security.entities.AppUser;
import com.app.security.repository.AppRoleRepository;
import com.app.security.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServiceAuthentication implements IServiceAuthentication {

    private final AppUserRepository appUserRepository;
    private final AppRoleRepository appRoleRepository;

    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Inscription ouverte à tous : l'id et les rôles reçus sont remplacés, sinon un visiteur
     * pourrait modifier un compte existant ou s'attribuer le rôle ADMIN.
     * Retourne null si le username existe déjà.
     */
    @Override
    public AppUser createAppUser(AppUser appUser) {
        Optional<AppUser> appUser1 = appUserRepository.findByUsername(appUser.getUsername());
        if (appUser1.isEmpty()) {
            appUser.setId(0);
            appUser.setRoles(List.of(appRoleRepository.findByRole("USER").get()));
            appUser.setPassword(passwordEncoder.encode(appUser.getPassword()));
            return appUserRepository.save(appUser);
        }
        else
            return null;
    }

    // retourne null si le rôle existe déjà
    @Override
    public AppRole createAppRole(AppRole appRole) {
        Optional<AppRole> appRole1 = appRoleRepository.findByRole(appRole.getRole());
        if (appRole1.isEmpty())
            return appRoleRepository.save(appRole);
        else
            return null;
    }

    // retourne false si l'utilisateur ou le rôle n'existe pas, ou si le rôle est déjà affecté
    @Override
    public Boolean addRoleToUser(String username, String role) {
        Optional<AppUser> appUser = appUserRepository.findByUsername(username);
        Optional<AppRole> appRole = appRoleRepository.findByRole(role);
        if (appUser.isPresent() && appRole.isPresent() && !appUser.get().getRoles().contains(appRole.get())) {
            appUser.get().getRoles().add(appRole.get());
            appUserRepository.save(appUser.get());
            return true;
        }
        return false;
    }

    @Override
    public AppUser loadAppUserByUsername(String username) {
        return appUserRepository.findByUsername(username).get();
    }
}
