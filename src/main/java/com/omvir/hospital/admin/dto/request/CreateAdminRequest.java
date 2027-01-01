package com.omvir.hospital.admin.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record CreateAdminRequest(@Email @NotBlank String email, @NotBlank @Size(min = 12) String password,
                                 @NotBlank String firstName, @NotBlank String lastName) {}
