package com.omvir.hospital.test.dto.request;

import com.omvir.hospital.test.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record OrderRequest(@NotNull Long consultationId, @NotBlank String testName, String reason, @NotNull TestOrderPriority priority) {}
