package com.omvir.hospital.doctor.dto.response;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record AvailabilityView(Long id, short dayOfWeek, LocalTime startTime, LocalTime endTime, int slotDurationMinutes) {}
