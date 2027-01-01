package com.omvir.hospital.auth.dto.response;

import com.omvir.hospital.auth.enums.Role;

public record TokenResponse(String accessToken, String refreshToken, long expiresInSeconds, Role role) {}
