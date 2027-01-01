package com.omvir.hospital.medicalrecord.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

public record HistoryRequest(@NotBlank String type, @NotBlank String description, LocalDate eventDate, String hospitalName, String notes) {}
