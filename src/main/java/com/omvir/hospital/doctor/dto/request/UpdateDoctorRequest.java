package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.*;

public record UpdateDoctorRequest(String firstName, String lastName, @Past LocalDate dateOfBirth,
                                  String gender, String phone, String alternatePhone, @Email String emailDisplay,
                                  @Size(max = 255) String profilePhotoUrl, String addressLine, String city,
                                  String state, String postalCode, String specialization, String qualification,
                                  @Min(0) Integer yearsOfExperience, String bio,
                                  @DecimalMin("0") BigDecimal consultationFee) {}
