package com.travely.auth.passwordreset.service;

import com.travely.auth.exceptions.InvalidResetTokenException;
import com.travely.auth.passwordreset.entities.PasswordResetToken;
import com.travely.auth.passwordreset.event.PasswordResetRequestedEvent;
import com.travely.auth.passwordreset.repository.PasswordResetTokenRepository;
import com.travely.auth.refreshtoken.service.RefreshTokenService;
import com.travely.auth.security.TokenHasher;
import com.travely.auth.security.ratelimit.RateLimitRule;
import com.travely.auth.security.ratelimit.RateLimiter;
import com.travely.auth.user.User;
import com.travely.auth.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    private final int expirationMinutes;
    private final RefreshTokenService refreshTokenService;
    private final RateLimiter rateLimiter;

    public PasswordResetService(UserRepository userRepository,
                                PasswordResetTokenRepository tokenRepository,
                                PasswordEncoder passwordEncoder,
                                ApplicationEventPublisher eventPublisher,
                                RefreshTokenService refreshTokenService,
                                RateLimiter rateLimiter,
                                @Value("${travely.password-reset.expiration-minutes}") int expirationMinutes) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
        this.refreshTokenService = refreshTokenService;
        this.rateLimiter = rateLimiter;
        this.expirationMinutes = expirationMinutes;
    }

    @Transactional
    public void requestReset(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        rateLimiter.consume(RateLimitRule.FORGOT_PASSWORD_PER_EMAIL, normalizedEmail);
        userRepository.findByEmail(normalizedEmail).ifPresent(this::createAndSendToken);
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken token = tokenRepository.findByTokenHash(TokenHasher.hash(rawToken))
                .filter(t -> !t.isUsed() && !t.isExpired())
                .orElseThrow(InvalidResetTokenException::new);

        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));

        LocalDateTime now = LocalDateTime.now();
        token.setUsedAt(now);
        tokenRepository.invalidateActiveTokens(user.getId(), now);

        refreshTokenService.revokeAll(user.getId());
    }

    private void createAndSendToken(User user) {
        LocalDateTime now = LocalDateTime.now();

        tokenRepository.invalidateActiveTokens(user.getId(), now);

        String rawToken = TokenHasher.generateRawToken();

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(TokenHasher.hash(rawToken));
        token.setExpiresAt(now.plusMinutes(expirationMinutes));
        tokenRepository.save(token);

        eventPublisher.publishEvent(new PasswordResetRequestedEvent(
                user.getEmail(),
                user.getFirstName(),
                rawToken,
                expirationMinutes
        ));
    }
}
