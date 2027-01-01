package com.omvir.hospital.doctor.dto.response;

import java.time.LocalDate;

public record ExperienceView(Long id, Long doctorId, String organization, String position,
                             LocalDate startDate, LocalDate endDate, String description) {}
