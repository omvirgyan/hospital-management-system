package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record LeaveRequest(@NotNull LocalDate startDate, @NotNull LocalDate endDate, String reason) {}
