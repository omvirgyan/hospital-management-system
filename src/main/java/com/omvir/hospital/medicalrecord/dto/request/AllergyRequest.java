package com.omvir.hospital.medicalrecord.dto.request;
import com.omvir.hospital.medicalrecord.enums.*;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record AllergyRequest(@NotBlank String allergen, String reaction, @NotNull AllergySeverity severity, String notes) {}

