package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;

public record EducationRequest(@NotBlank String degree, @NotBlank String institution,
                               @Min(1900) Integer graduationYear, String description) {}
