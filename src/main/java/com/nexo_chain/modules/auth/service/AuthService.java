package com.nexo_chain.modules.auth.service;

import com.nexo_chain.modules.auth.dto.*;
import com.nexo_chain.modules.auth.providers.CustomUserDetails;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.modules.users.dto.UserResponseDTO;
import org.springframework.security.core.Authentication;

import java.util.UUID;

public interface AuthService {
    void register(RegisterUserDTO dto);
    LoginResponseDTO login(LoginUserDTO dto);
    UserResponseDTO me(Authentication authentication);
    RefreshTokenResponseDTO refresh(String refreshToken);
    Authentication getAuthentication();
    CustomUserDetails getCurrentUserDetails();
    UUID getCurrentUserId();
    UserRole getCurrentRole();
}
