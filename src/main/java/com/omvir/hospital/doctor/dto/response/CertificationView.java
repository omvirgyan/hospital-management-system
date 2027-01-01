package com.omvir.hospital.doctor.dto.response;

import java.time.LocalDate;

public record CertificationView(Long id, Long doctorId, String name, String issuingOrganization,
                                LocalDate issueDate, LocalDate expiryDate, String documentUrl) {}
