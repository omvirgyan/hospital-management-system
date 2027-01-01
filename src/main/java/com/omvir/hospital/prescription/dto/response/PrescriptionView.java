package com.omvir.hospital.prescription.dto.response;

import com.omvir.hospital.prescription.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;


public record PrescriptionView(Long id, Long consultationId, Long patientId, PrescriptionStatus status, List<ItemResponse> items) {}
