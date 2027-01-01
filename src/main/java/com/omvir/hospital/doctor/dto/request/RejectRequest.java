package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record RejectRequest(@NotBlank String reason) {}
