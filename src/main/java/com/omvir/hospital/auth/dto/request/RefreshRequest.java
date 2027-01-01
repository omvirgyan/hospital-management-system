package com.omvir.hospital.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

public record RefreshRequest(@NotBlank String refreshToken) {}
