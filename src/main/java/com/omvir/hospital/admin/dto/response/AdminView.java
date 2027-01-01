package com.omvir.hospital.admin.dto.response;

import com.omvir.hospital.auth.enums.Status;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

public record AdminView(Long id, String email, Status status) {}
