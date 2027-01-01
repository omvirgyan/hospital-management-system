package com.omvir.hospital.medicalrecord.dto.response;
import com.omvir.hospital.medicalrecord.enums.*;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record ConditionView(Long id, String conditionName, String description, PatientConditionStatus status, String notes) {}

