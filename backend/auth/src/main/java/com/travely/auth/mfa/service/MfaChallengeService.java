package com.travely.auth.mfa.service;

import com.travely.auth.exceptions.InvalidMfaChallengeException;
import com.travely.auth.exceptions.InvalidMfaCodeException;
import com.travely.auth.mfa.entities.MfaChallenge;
import com.travely.auth.mfa.repository.MfaChallengeRepository;
import com.travely.auth.security.TokenHasher;
import com.travely.auth.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class MfaChallengeService {

    private final MfaChallengeRepository challengeRepository;
    private final MfaService mfaService;
    private final int expirationMinutes;
    private final int maxAttempts;

    public MfaChallengeService(MfaChallengeRepository challengeRepository,
                               MfaService mfaService,
                               @Value("${travely.mfa.challenge-expiration-minutes}") int expirationMinutes,
                               @Value("${travely.mfa.max-attempts}") int maxAttempts) {
        this.challengeRepository = challengeRepository;
        this.mfaService = mfaService;
        this.expirationMinutes = expirationMinutes;
        this.maxAttempts = maxAttempts;
    }

    @Transactional
    public String create(User user) {
        String rawToken = TokenHasher.generateRawToken();

        MfaChallenge challenge = new MfaChallenge();
        challenge.setUser(user);
        challenge.setTokenHash(TokenHasher.hash(rawToken));
        challenge.setExpiresAt(LocalDateTime.now().plusMinutes(expirationMinutes));
        challengeRepository.save(challenge);

        return rawToken;
    }

    @Transactional(noRollbackFor = InvalidMfaCodeException.class)
    public User complete(String rawToken, String code) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidMfaChallengeException();
        }

        MfaChallenge challenge = challengeRepository.findByTokenHash(TokenHasher.hash(rawToken))
                .filter(c -> c.isUsable(maxAttempts))
                .orElseThrow(InvalidMfaChallengeException::new);

        challenge.setAttempts(challenge.getAttempts() + 1);

        if (!mfaService.verifySecondFactor(challenge.getUser(), code)) {
            throw new InvalidMfaCodeException();
        }

        challenge.setCompletedAt(LocalDateTime.now());
        return challenge.getUser();
    }
}
