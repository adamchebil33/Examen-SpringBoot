package com.app.security.service;

import com.app.security.dto.AppUserDTO;
import com.app.security.dto.SignUpDTO;
import com.app.security.entities.AppRole;
import com.app.security.entities.AppUser;
import com.app.security.mapper.AppUserMapper;
import com.app.security.repository.AppRoleRepository;
import com.app.security.repository.AppUserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class ServiceAuthentication implements IServiceAuthentication {

    private final AppUserRepository appUserRepository;
    private final AppRoleRepository appRoleRepository;
    private final AppUserMapper appUserMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * Inscription : le mot de passe est chiffré et l'utilisateur reçoit toujours le rôle USER.
     * Retourne null si une donnée manque ou si le username est déjà utilisé.
     */
    @Override
    public AppUserDTO createAppUser(SignUpDTO dto) {
        if (dto.getUsername() == null || dto.getPassword() == null || dto.getEmail() == null
                || appUserRepository.findByUsername(dto.getUsername()).isPresent())
            return null;

        AppUser appUser = appUserMapper.toEntity(dto);
        appUser.setPassword(passwordEncoder.encode(dto.getPassword()));
        appRoleRepository.findByRole("USER").ifPresent(role -> appUser.getRoles().add(role));
        return appUserMapper.toDTO(appUserRepository.save(appUser));
    }

    // retourne null si le rôle existe déjà
    @Override
    public AppRole createAppRole(String role) {
        if (appRoleRepository.findByRole(role).isPresent())
            return null;
        AppRole appRole = new AppRole();
        appRole.setRole(role);
        return appRoleRepository.save(appRole);
    }

    // retourne false si l'utilisateur ou le rôle n'existe pas, ou si le rôle est déjà affecté
    @Override
    public Boolean addRoleToUser(String username, String role) {
        Optional<AppUser> appUser = appUserRepository.findByUsername(username);
        Optional<AppRole> appRole = appRoleRepository.findByRole(role);
        if (appUser.isEmpty() || appRole.isEmpty() || appUser.get().getRoles().contains(appRole.get()))
            return false;
        appUser.get().getRoles().add(appRole.get());
        appUserRepository.save(appUser.get());
        return true;
    }

    @Override
    public AppUser loadAppUserByUsername(String username) {
        return appUserRepository.findByUsername(username).orElse(null);
    }
}
