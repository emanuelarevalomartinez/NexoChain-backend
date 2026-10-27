package com.nexo_chain.modules.auth.service;

import com.nexo_chain.config.security.JwtGenerator;
import com.nexo_chain.modules.auth.dto.RefreshTokenResponseDTO;
import com.nexo_chain.modules.auth.entity.RefreshTokenEntity;
import com.nexo_chain.modules.auth.repository.RefreshTokenRepository;
import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import io.jsonwebtoken.Claims;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final JwtGenerator jwtGenerator;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditLogService auditLogService;

    public RefreshTokenServiceImpl(JwtGenerator jwtGenerator, RefreshTokenRepository refreshTokenRepository, AuditLogService auditLogService) {
        this.jwtGenerator = jwtGenerator;
        this.refreshTokenRepository = refreshTokenRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    public String createAndSaveRefreshToken(UserEntity user) {
        return saveRefreshToken(user);
    }


    @Override
    @Transactional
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

        auditLogService.record(
                "AUTH_TOKEN_REFRESHED",
                "AUTH",
                user.getId(),
                user.getCompany() != null ? user.getCompany().getId() : null,
                user.getId(),
                Map.of("email", user.getEmail())
        );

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
