package com.omvir.hospital.medicalrecord.dto.response;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

public record VaccinationView(Long id, String vaccineName, String dose, LocalDate administeredDate, LocalDate nextDueDate, String notes) {}
