package com.omvir.hospital.test.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record ResultRequest(@NotNull Long testOrderId, @NotBlank String result, String unit, String referenceRange, String remarks) {}
