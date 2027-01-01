package com.omvir.hospital.patient.dto.response;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import com.omvir.hospital.patient.enums.PatientStatus;

public record PatientView(Long id, String patientNumber, String firstName, String lastName, LocalDate dateOfBirth,
                          String gender, String bloodGroup, String phone, String alternatePhone, String emailDisplay,
                          String profilePhotoUrl,
                          String addressLine, String city, String state, String postalCode, String country,
                          String emergencyContactName, String emergencyContactPhone, String emergencyContactRelation,
                          PatientStatus status) {}
