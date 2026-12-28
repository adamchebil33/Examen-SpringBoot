package com.app.security.mapper;

import com.app.security.dto.AppUserDTO;
import com.app.security.dto.SignUpDTO;
import com.app.security.entities.AppRole;
import com.app.security.entities.AppUser;
import org.springframework.stereotype.Component;

/**
 * Conversion entre l'entité AppUser et ses DTO.
 */
@Component
public class AppUserMapper {

    // le mot de passe est chiffré et le rôle affecté par le service
    public AppUser toEntity(SignUpDTO dto) {
        AppUser appUser = new AppUser();
        appUser.setUsername(dto.getUsername());
        appUser.setEmail(dto.getEmail());
        return appUser;
    }

    public AppUserDTO toDTO(AppUser appUser) {
        return new AppUserDTO(appUser.getId(), appUser.getUsername(), appUser.getEmail(),
                appUser.getRoles().stream().map(AppRole::getRole).toList());
    }
}
