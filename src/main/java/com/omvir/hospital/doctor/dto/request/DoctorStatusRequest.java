package com.omvir.hospital.doctor.dto.request;

import com.omvir.hospital.doctor.enums.DoctorStatus;
import jakarta.validation.constraints.NotNull;

public record DoctorStatusRequest(@NotNull DoctorStatus status) {}
