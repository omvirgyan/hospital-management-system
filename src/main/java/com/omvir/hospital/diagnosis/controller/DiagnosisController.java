package com.omvir.hospital.diagnosis.controller;

import com.omvir.hospital.diagnosis.dto.request.DiagnosisRequest;
import com.omvir.hospital.diagnosis.dto.response.DiagnosisView;
import com.omvir.hospital.diagnosis.service.DiagnosisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
public class DiagnosisController {
    private final DiagnosisService service;
    @PostMapping("/api/v1/diagnoses") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public DiagnosisView create(@Valid @RequestBody DiagnosisRequest request) { return service.diagnosis(request); }

    @GetMapping("/api/v1/patients/{patientId}/diagnoses") 
    public List<DiagnosisView> list(@PathVariable Long patientId) { return service.diagnoses(patientId); }
}
