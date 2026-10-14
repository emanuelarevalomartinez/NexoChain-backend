package com.nexo_chain.modules.auth.service;

import com.nexo_chain.config.security.JwtGenerator;
import com.nexo_chain.modules.auth.dto.RefreshTokenResponseDTO;
import com.nexo_chain.modules.auth.entity.RefreshTokenEntity;
import com.nexo_chain.modules.auth.repository.RefreshTokenRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import io.jsonwebtoken.Claims;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final JwtGenerator jwtGenerator;
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenServiceImpl(JwtGenerator jwtGenerator, RefreshTokenRepository refreshTokenRepository) {
        this.jwtGenerator = jwtGenerator;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public String createAndSaveRefreshToken(UserEntity user) {
        return saveRefreshToken(user);
    }


    @Override
    public RefreshTokenResponseDTO validateAndSaveNewRefreshToken(String refreshToken) {
        if (!jwtGenerator.validateToken(refreshToken)) {
            throw new ApplicationException(ErrorMessage.JWT_EXPIRED, "");
        }

        if (!jwtGenerator.isRefreshToken(refreshToken)) {
            throw new ApplicationException(ErrorMessage.JWT_INVALID_TYPE, "");
        }

        String tokenHash = hashToken(refreshToken);

        RefreshTokenEntity storedToken = refreshTokenRepository
                .findByTokenHashAndRevokedFalse(tokenHash)
                .orElseThrow(() ->
                        new ApplicationException(ErrorMessage.REFRESH_TOKEN_REVOKED, "")
                );

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        UserEntity user = storedToken.getUser();

        String newAccessToken = jwtGenerator.generateAccessToken(user);
        String newRefreshToken = this.createAndSaveRefreshToken(user);

        return new RefreshTokenResponseDTO(
                newAccessToken,
                newRefreshToken
        );
    }

    private String saveRefreshToken(UserEntity user) {

        String refreshToken = jwtGenerator.generateRefreshToken(user);

        Date jwtExpiry = jwtGenerator.getClaimFromToken(
                refreshToken,
                Claims::getExpiration
        );

        Instant expiry = jwtExpiry.toInstant();

        RefreshTokenEntity tokenEntity = new RefreshTokenEntity();
        tokenEntity.setUser(user);
        tokenEntity.setTokenHash(hashToken(refreshToken));
        tokenEntity.setExpiresAt(expiry);
        tokenEntity.setRevoked(false);

        refreshTokenRepository.save(tokenEntity);

        return refreshToken;
    }

    private String hashToken(String token) {
        return DigestUtils.sha256Hex(token);
    }
}
