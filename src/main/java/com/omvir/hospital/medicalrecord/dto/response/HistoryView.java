package com.omvir.hospital.medicalrecord.dto.response;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

public record HistoryView(Long id, String type, String description, LocalDate eventDate, String hospitalName, String notes) {}
