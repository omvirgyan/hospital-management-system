package com.omvir.hospital.admin.dto.request;

import com.omvir.hospital.auth.enums.Status;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record ChangeStatusRequest(@NotNull Status status) {}
