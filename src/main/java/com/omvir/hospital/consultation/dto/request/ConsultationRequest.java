package com.omvir.hospital.consultation.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record ConsultationRequest(@NotNull Long appointmentId, String symptoms, String clinicalNotes, String diagnosisSummary) {}
