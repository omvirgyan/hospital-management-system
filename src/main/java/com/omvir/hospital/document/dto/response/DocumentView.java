package com.omvir.hospital.document.dto.response;

import com.omvir.hospital.document.enums.DocumentType;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

public record DocumentView(Long id, DocumentType documentType, String fileName, String description, LocalDateTime uploadedAt) {}
