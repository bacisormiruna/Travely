package com.travely.auth.authentication.service;

import com.travely.auth.authentication.dtos.*;
import com.travely.auth.authentication.mappers.UserMapper;
import com.travely.auth.exceptions.*;
import com.travely.auth.mfa.service.MfaChallengeService;
import com.travely.auth.refreshtoken.service.RefreshTokenService;
import com.travely.auth.user.Role;
import com.travely.auth.user.User;
import com.travely.auth.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final RefreshTokenService refreshTokenService;
    private final MfaChallengeService mfaChallengeService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setRole(Role.TOURIST);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public LoginResult login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        if (user.isTotpEnabled()) {
            String mfaToken = mfaChallengeService.create(user);
            return new LoginResult(LoginResponse.mfaRequired(mfaToken), null);
        }

        String refreshToken = refreshTokenService.createFor(user);
        return new LoginResult(LoginResponse.completed(buildAuthResponse(user)), refreshToken);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        return userRepository.findById(userId)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthResult refresh(String rawRefreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(rawRefreshToken);
        return new AuthResult(buildAuthResponse(rotation.user()), rotation.newRawToken());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateToken(user);
        return new AuthResponse(accessToken, "Bearer", jwtService.getExpirationSeconds(), userMapper.toResponse(user));
    }

    @Transactional(noRollbackFor = InvalidMfaCodeException.class)
    public AuthResult completeMfaLogin(String mfaToken, String code) {
        User user = mfaChallengeService.complete(mfaToken, code);
        String refreshToken = refreshTokenService.createFor(user);
        return new AuthResult(buildAuthResponse(user), refreshToken);
    }
}
