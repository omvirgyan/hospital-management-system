package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CertificationRequest(@NotBlank String name, String issuingOrganization,
                                   LocalDate issueDate, LocalDate expiryDate,
                                   @Size(max = 255) String documentUrl) {}
