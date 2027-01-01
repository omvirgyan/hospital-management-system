package com.omvir.hospital.prescription.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record ItemRequest(@NotBlank String medicineName, String dosage, String frequency, String route, String duration, String quantity, String instructions) {}
