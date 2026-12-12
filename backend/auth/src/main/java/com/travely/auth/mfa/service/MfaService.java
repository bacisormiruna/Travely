package com.travely.auth.mfa.service;

import com.travely.auth.exceptions.ConflictException;
import com.travely.auth.exceptions.InvalidMfaCodeException;
import com.travely.auth.exceptions.ResourceNotFoundException;
import com.travely.auth.mfa.TotpService;
import com.travely.auth.mfa.dtos.MfaSetupResponse;
import com.travely.auth.mfa.dtos.MfaStatusResponse;
import com.travely.auth.mfa.dtos.RecoveryCodesResponse;
import com.travely.auth.mfa.entities.RecoveryCode;
import com.travely.auth.mfa.repository.RecoveryCodeRepository;
import com.travely.auth.security.TokenHasher;
import com.travely.auth.security.twofactor.SecretEncryptor;
import com.travely.auth.user.User;
import com.travely.auth.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalLong;

@Service
public class MfaService {

    private static final String RECOVERY_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RecoveryCodeRepository recoveryCodeRepository;
    private final TotpService totpService;
    private final SecretEncryptor secretEncryptor;
    private final PasswordEncoder passwordEncoder;
    private final int recoveryCodesCount;

    public MfaService(UserRepository userRepository,
                      RecoveryCodeRepository recoveryCodeRepository,
                      TotpService totpService,
                      SecretEncryptor secretEncryptor,
                      PasswordEncoder passwordEncoder,
                      @Value("${travely.mfa.recovery-codes-count}") int recoveryCodesCount) {
        this.userRepository = userRepository;
        this.recoveryCodeRepository = recoveryCodeRepository;
        this.totpService = totpService;
        this.secretEncryptor = secretEncryptor;
        this.passwordEncoder = passwordEncoder;
        this.recoveryCodesCount = recoveryCodesCount;
    }

    @Transactional(readOnly = true)
    public MfaStatusResponse getStatus(Long userId) {
        User user = getUser(userId);
        long remaining = user.isTotpEnabled() ? recoveryCodeRepository.countByUserIdAndUsedAtIsNull(userId) : 0;
        return new MfaStatusResponse(user.isTotpEnabled(), remaining);
    }

    @Transactional
    public MfaSetupResponse setup(Long userId) {
        User user = getUser(userId);
        if (user.isTotpEnabled()) {
            throw new ConflictException("Two-factor authentication is already enabled");
        }

        String secret = totpService.generateSecret();
        user.setTotpSecret(secretEncryptor.encrypt(secret));
        user.setTotpLastUsedStep(null);

        return new MfaSetupResponse(secret, totpService.buildOtpAuthUri(user.getEmail(), secret));
    }

    @Transactional
    public RecoveryCodesResponse enable(Long userId, String code) {
        User user = getUser(userId);
        if (user.isTotpEnabled()) {
            throw new ConflictException("Two-factor authentication is already enabled");
        }
        if (user.getTotpSecret() == null) {
            throw new ConflictException("Start the setup before enabling two-factor authentication");
        }

        OptionalLong step = totpService.verify(decryptSecret(user), code, user.getTotpLastUsedStep());
        if (step.isEmpty()) {
            throw new InvalidMfaCodeException();
        }

        user.setTotpEnabled(true);
        user.setTotpLastUsedStep(step.getAsLong());

        return new RecoveryCodesResponse(generateRecoveryCodes(user));
    }

    @Transactional
    public void disable(Long userId, String password, String code) {
        User user = getUser(userId);
        if (!user.isTotpEnabled()) {
            throw new ConflictException("Two-factor authentication is not enabled");
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash()) || !verifySecondFactor(user, code)) {
            throw new InvalidMfaCodeException();
        }

        user.setTotpEnabled(false);
        user.setTotpSecret(null);
        user.setTotpLastUsedStep(null);
        recoveryCodeRepository.deleteAllByUserId(userId);
    }

    @Transactional
    public boolean verifySecondFactor(User user, String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        String trimmed = code.trim();

        OptionalLong step = totpService.verify(decryptSecret(user), trimmed, user.getTotpLastUsedStep());
        if (step.isPresent()) {
            user.setTotpLastUsedStep(step.getAsLong());
            return true;
        }

        String normalized = normalizeRecoveryCode(trimmed);
        return recoveryCodeRepository
                .findByUserIdAndCodeHashAndUsedAtIsNull(user.getId(), TokenHasher.hash(normalized))
                .map(recoveryCode -> {
                    recoveryCode.setUsedAt(LocalDateTime.now());
                    return true;
                })
                .orElse(false);
    }

    private List<String> generateRecoveryCodes(User user) {
        recoveryCodeRepository.deleteAllByUserId(user.getId());

        List<String> codes = new ArrayList<>();
        for (int i = 0; i < recoveryCodesCount; i++) {
            String code = randomRecoveryCode();
            codes.add(code);

            RecoveryCode entity = new RecoveryCode();
            entity.setUser(user);
            entity.setCodeHash(TokenHasher.hash(normalizeRecoveryCode(code)));
            recoveryCodeRepository.save(entity);
        }
        return codes;
    }

    private String randomRecoveryCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (i == 4) {
                sb.append('-');
            }
            sb.append(RECOVERY_ALPHABET.charAt(SECURE_RANDOM.nextInt(RECOVERY_ALPHABET.length())));
        }
        return sb.toString();
    }

    private String normalizeRecoveryCode(String code) {
        return code.replace("-", "").replace(" ", "").toUpperCase(Locale.ROOT);
    }

    private String decryptSecret(User user) {
        return secretEncryptor.decrypt(user.getTotpSecret());
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
