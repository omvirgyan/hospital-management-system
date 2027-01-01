package com.omvir.hospital.admin.dto.response;

import com.omvir.hospital.auth.enums.Status;
import java.time.LocalDateTime;

public record AdminDirectoryView(Long id, String firstName, String lastName, String email,
                                 Status status, LocalDateTime lastLoginAt) {}
