package com.omvir.hospital.doctor.dto.response;

import com.omvir.hospital.doctor.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record ApplicationView(Long id, String firstName, String lastName, String email, String phone,
                              String specialization, String qualification, String licenseNumber,
                              Integer experienceYears, String documentUrl, DoctorApplicationStatus status,
                              LocalDateTime createdAt, LocalDateTime reviewedAt, String rejectionReason) {}
