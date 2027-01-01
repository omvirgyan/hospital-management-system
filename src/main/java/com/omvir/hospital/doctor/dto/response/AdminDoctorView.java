package com.omvir.hospital.doctor.dto.response;

import com.omvir.hospital.doctor.enums.DoctorStatus;
import java.time.LocalDateTime;

public record AdminDoctorView(Long id, String firstName, String lastName, String email,
                              String specialization, String qualification, String licenseNumber,
                              Integer yearsOfExperience, DoctorStatus status,
                              LocalDateTime updatedAt, LocalDateTime lastLoginAt) {}
