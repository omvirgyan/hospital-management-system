package com.omvir.hospital.diagnosis.dto.response;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record DiagnosisView(Long id, Long consultationId, String conditionName, String description) {}
