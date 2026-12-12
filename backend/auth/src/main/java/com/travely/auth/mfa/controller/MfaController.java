package com.travely.auth.mfa.controller;

import com.travely.auth.mfa.dtos.*;
import com.travely.auth.mfa.service.MfaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/2fa")
@RequiredArgsConstructor
public class MfaController {

    private final MfaService mfaService;

    @GetMapping
    public MfaStatusResponse status(@AuthenticationPrincipal Jwt jwt) {
        return mfaService.getStatus(userId(jwt));
    }

    @PostMapping("/setup")
    public MfaSetupResponse setup(@AuthenticationPrincipal Jwt jwt) {
        return mfaService.setup(userId(jwt));
    }

    @PostMapping("/enable")
    public RecoveryCodesResponse enable(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody EnableMfaRequest request) {
        return mfaService.enable(userId(jwt), request.code());
    }

    @PostMapping("/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disable(@AuthenticationPrincipal Jwt jwt,
                        @Valid @RequestBody DisableMfaRequest request) {
        mfaService.disable(userId(jwt), request.password(), request.code());
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
