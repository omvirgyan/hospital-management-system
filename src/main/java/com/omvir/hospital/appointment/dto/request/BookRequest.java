package com.omvir.hospital.appointment.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record BookRequest(@NotNull Long doctorId, @NotNull LocalDate date, @NotNull LocalTime startTime, String reason) {}
