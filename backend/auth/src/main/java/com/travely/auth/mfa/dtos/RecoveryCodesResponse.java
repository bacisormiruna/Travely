package com.travely.auth.mfa.dtos;

import java.util.List;

public record RecoveryCodesResponse(List<String> recoveryCodes) {}
