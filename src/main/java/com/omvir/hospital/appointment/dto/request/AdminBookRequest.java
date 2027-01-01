package com.omvir.hospital.appointment.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record AdminBookRequest(@NotNull Long patientId, @NotNull Long doctorId,
                               @NotNull LocalDate date, @NotNull LocalTime startTime, String reason) {}
