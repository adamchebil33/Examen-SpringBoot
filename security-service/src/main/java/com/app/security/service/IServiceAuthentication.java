package com.app.security.service;

import com.app.security.dto.AppUserDTO;
import com.app.security.dto.SignUpDTO;
import com.app.security.entities.AppRole;
import com.app.security.entities.AppUser;

public interface IServiceAuthentication {
    AppUserDTO createAppUser(SignUpDTO dto);
    AppRole createAppRole(String role);
    Boolean addRoleToUser(String username, String role);
    AppUser loadAppUserByUsername(String username);
}
