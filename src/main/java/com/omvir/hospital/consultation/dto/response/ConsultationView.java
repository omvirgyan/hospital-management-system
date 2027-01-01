package com.omvir.hospital.consultation.dto.response;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record ConsultationView(Long id, Long appointmentId, Long patientId, Long doctorId, String symptoms, String clinicalNotes, String diagnosisSummary, java.time.LocalDateTime startedAt) {}
