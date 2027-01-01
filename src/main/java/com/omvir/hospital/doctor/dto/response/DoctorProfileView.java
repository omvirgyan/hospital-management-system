package com.omvir.hospital.doctor.dto.response;

import com.omvir.hospital.doctor.enums.DoctorStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DoctorProfileView(Long id, String firstName, String lastName, String profilePhotoUrl,
                                LocalDate dateOfBirth, String gender, String phone, String alternatePhone,
                                String emailDisplay, String addressLine, String city, String state, String postalCode,
                                String specialization, String qualification, String licenseNumber,
                                Integer yearsOfExperience, String bio, BigDecimal consultationFee,
                                DoctorStatus status) {}
