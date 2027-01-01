package com.omvir.hospital.diagnosis.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record DiagnosisRequest(@NotNull Long consultationId, @NotBlank String conditionName, String description) {}
