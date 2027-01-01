package com.omvir.hospital.hospital.dto.response;

import com.omvir.hospital.hospital.enums.HospitalStatus;

public record HospitalView(Long id, String name, String registrationNumber, String contactEmail,
                           String contactPhone, String website, String addressLine, String city,
                           String state, String postalCode, String country, HospitalStatus status) {}
