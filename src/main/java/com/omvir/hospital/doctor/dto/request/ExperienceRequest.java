package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ExperienceRequest(@NotBlank String organization, String position,
                                LocalDate startDate, LocalDate endDate, String description) {}
