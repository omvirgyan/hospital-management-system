package com.omvir.hospital.medicalrecord.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

public record VaccinationRequest(@NotBlank String vaccineName, String dose, LocalDate administeredDate, LocalDate nextDueDate, String notes) {}
