package com.app.security.service;

import com.app.security.entities.AppRole;
import com.app.security.entities.AppUser;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Indique à Spring Security comment trouver un utilisateur dans notre BD.
 */
@Service
@AllArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final IServiceAuthentication iServiceAuthentication;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser appUser = iServiceAuthentication.loadAppUserByUsername(username);
        if (appUser == null)
            throw new UsernameNotFoundException("Utilisateur " + username + " introuvable");

        String[] roles = appUser.getRoles().stream().map(AppRole::getRole).toArray(String[]::new);

        return User
                .withUsername(appUser.getUsername())
                .password(appUser.getPassword())
                .roles(roles) // ajoute le préfixe ROLE_
                .build();
    }
}
