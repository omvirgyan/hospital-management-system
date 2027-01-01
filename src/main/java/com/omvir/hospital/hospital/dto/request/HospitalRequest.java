package com.omvir.hospital.hospital.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record HospitalRequest(@NotBlank String name, String registrationNumber, @Email String contactEmail,
                              String contactPhone, String website, String addressLine, String city,
                              String state, String postalCode, String country) {}
