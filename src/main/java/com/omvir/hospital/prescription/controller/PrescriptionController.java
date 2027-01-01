package com.omvir.hospital.prescription.controller;

import com.omvir.hospital.prescription.dto.request.PrescriptionRequest;
import com.omvir.hospital.prescription.dto.response.PrescriptionView;
import com.omvir.hospital.prescription.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
public class PrescriptionController {
    private final PrescriptionService service;
    @PostMapping("/api/v1/prescriptions") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public PrescriptionView create(@Valid @RequestBody PrescriptionRequest request) { return service.prescription(request); }

    @GetMapping("/api/v1/patients/{patientId}/prescriptions") 
    public List<PrescriptionView> list(@PathVariable Long patientId) { return service.prescriptions(patientId); }
}
