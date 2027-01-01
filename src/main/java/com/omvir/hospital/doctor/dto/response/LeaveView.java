package com.omvir.hospital.doctor.dto.response;

import com.omvir.hospital.doctor.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record LeaveView(Long id, LocalDate startDate, LocalDate endDate, DoctorLeaveStatus status) {}
