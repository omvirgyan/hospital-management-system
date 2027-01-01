package com.omvir.hospital.doctor.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;

public record ApplicationRequest(@NotBlank String firstName, @NotBlank String lastName, @Email @NotBlank String email,
                                     @NotBlank String specialization, String qualification, @NotBlank String licenseNumber,
                                     String phone, @NotBlank @Size(min = 8)
                                     @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).*$",
                                             message = "Password must contain uppercase, lowercase, number, and special character")
                                     String password) {}
