package com.omvir.hospital.patient.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

public record UpdatePatientRequest(@NotBlank String firstName, @NotBlank String lastName, @Past @NotNull LocalDate dateOfBirth,
                                   String gender, String bloodGroup, String phone, String alternatePhone,
                                   @Email String emailDisplay,
                                   @Size(max = 255) String profilePhotoUrl, String addressLine, String city,
                                   String state, String postalCode, String country,
                                   String emergencyContactName, String emergencyContactPhone,
                                   String emergencyContactRelation) {}
