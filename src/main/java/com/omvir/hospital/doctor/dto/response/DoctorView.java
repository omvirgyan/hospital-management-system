package com.omvir.hospital.doctor.dto.response;

import com.omvir.hospital.doctor.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.*;

public record DoctorView(Long id, String firstName, String lastName, String specialization, String qualification,
                         String licenseNumber, Integer yearsOfExperience, String bio, String profilePhotoUrl,
                         DoctorStatus status, BigDecimal consultationFee) {}
