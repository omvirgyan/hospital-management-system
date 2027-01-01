package com.omvir.hospital.test.dto.response;

import com.omvir.hospital.test.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record OrderView(Long id, Long consultationId, Long patientId, String testName, TestOrderStatus status) {}
