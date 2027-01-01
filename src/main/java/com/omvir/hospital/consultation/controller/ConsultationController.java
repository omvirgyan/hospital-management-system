package com.omvir.hospital.consultation.controller;

import com.omvir.hospital.consultation.dto.request.ConsultationRequest;
import com.omvir.hospital.consultation.dto.response.ConsultationView;
import com.omvir.hospital.consultation.service.ConsultationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor
public class ConsultationController {
    private final ConsultationService service;
    @PostMapping("/api/v1/consultations") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public ConsultationView create(@Valid @RequestBody ConsultationRequest request) { return service.consultation(request); }

    @PostMapping("/api/v1/consultations/{id}/start") @PreAuthorize("hasRole('DOCTOR')")
    public ConsultationView start(@PathVariable Long id) { return service.start(id); }

    @GetMapping("/api/v1/consultations/{id}") 
    public ConsultationView get(@PathVariable Long id) { return service.consultation(id); }
}
