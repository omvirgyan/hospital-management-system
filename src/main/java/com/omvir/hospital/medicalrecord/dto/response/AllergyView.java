package com.omvir.hospital.medicalrecord.dto.response;
import com.omvir.hospital.medicalrecord.enums.*;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record AllergyView(Long id, String allergen, String reaction, AllergySeverity severity, String notes) {}

