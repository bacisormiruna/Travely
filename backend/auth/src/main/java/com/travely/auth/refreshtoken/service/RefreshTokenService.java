package com.travely.auth.refreshtoken.service;

import com.travely.auth.exceptions.InvalidRefreshTokenException;
import com.travely.auth.refreshtoken.entities.RefreshToken;
import com.travely.auth.refreshtoken.repository.RefreshTokenRepository;
import com.travely.auth.security.TokenHasher;
import com.travely.auth.user.User;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    @Getter
    private final Duration validity;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${travely.refresh-token.expiration-days}") long expirationDays) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.validity = Duration.ofDays(expirationDays);
    }

    public record Rotation(User user, String newRawToken) {}

    @Transactional
    public String createFor(User user) {
        String rawToken = TokenHasher.generateRawToken();

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setTokenHash(TokenHasher.hash(rawToken));
        token.setExpiresAt(LocalDateTime.now().plus(validity));
        refreshTokenRepository.save(token);

        return rawToken;
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Rotation rotate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }

        RefreshToken current = refreshTokenRepository.findByTokenHash(TokenHasher.hash(rawToken))
                .orElseThrow(InvalidRefreshTokenException::new);

        LocalDateTime now = LocalDateTime.now();

        if (current.isRevoked()) {
            Long userId = current.getUser().getId();
            refreshTokenRepository.revokeAllActiveByUserId(userId, now);
            log.warn("Refresh token reuse detected for user {}: all sessions revoked", userId);
            throw new InvalidRefreshTokenException();
        }

        if (current.isExpired()) {
            throw new InvalidRefreshTokenException();
        }

        current.setRevokedAt(now);
        String newRawToken = createFor(current.getUser());

        return new Rotation(current.getUser(), newRawToken);
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(TokenHasher.hash(rawToken))
                .filter(token -> !token.isRevoked())
                .ifPresent(token -> token.setRevokedAt(LocalDateTime.now()));
    }

    @Transactional
    public void revokeAll(Long userId) {
        refreshTokenRepository.revokeAllActiveByUserId(userId, LocalDateTime.now());
    }
}
