package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record AvailabilityRequest(@Min(1) @Max(7) short dayOfWeek, @NotNull LocalTime startTime,
                                      @NotNull LocalTime endTime, @Min(5) int slotDurationMinutes) {}
