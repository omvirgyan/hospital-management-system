package com.omvir.hospital.test.dto.response;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record ResultView(Long id, Long testOrderId, Long patientId, String result, String unit, String referenceRange) {}
