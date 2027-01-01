package com.omvir.hospital.medicalrecord.dto.request;
import com.omvir.hospital.medicalrecord.enums.*;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

public record ConditionRequest(@NotBlank String conditionName, String description, LocalDate diagnosedDate,
                                   @NotNull PatientConditionStatus status, String notes) {}

