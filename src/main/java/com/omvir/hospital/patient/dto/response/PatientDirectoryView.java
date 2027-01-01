package com.omvir.hospital.patient.dto.response;

import com.omvir.hospital.patient.enums.PatientStatus;
import java.time.LocalDateTime;

public record PatientDirectoryView(Long id, String patientNumber, String firstName, String lastName,
                                   PatientStatus status, LocalDateTime createdAt) {}
