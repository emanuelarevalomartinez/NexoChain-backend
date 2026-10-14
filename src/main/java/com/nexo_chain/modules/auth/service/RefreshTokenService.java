package com.nexo_chain.modules.auth.service;

import com.nexo_chain.modules.auth.dto.RefreshTokenResponseDTO;
import com.nexo_chain.modules.users.entity.UserEntity;

public interface RefreshTokenService {
    String createAndSaveRefreshToken(UserEntity user);
    RefreshTokenResponseDTO validateAndSaveNewRefreshToken(String refreshToken);
}
