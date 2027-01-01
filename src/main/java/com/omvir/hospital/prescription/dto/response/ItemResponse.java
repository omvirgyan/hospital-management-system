package com.omvir.hospital.prescription.dto.response;

public record ItemResponse(String medicineName, String dosage, String frequency, String route,
                           String duration, String quantity, String instructions) {}
