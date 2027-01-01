package com.omvir.hospital.prescription.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

public record PrescriptionRequest(@NotNull Long consultationId, String instructions, @NotEmpty List<@Valid ItemRequest> items) {}
