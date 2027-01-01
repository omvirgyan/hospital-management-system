package com.omvir.hospital.appointment.dto.response;

import com.omvir.hospital.appointment.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record AppointmentView(Long id, Long doctorId, Long patientId, String doctorName, String patientName, LocalDate date, LocalTime startTime,
                                  LocalTime endTime, AppointmentStatus status, String reason) {}
