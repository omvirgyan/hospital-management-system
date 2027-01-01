package com.omvir.hospital.patient.controller;

import com.omvir.hospital.patient.dto.response.PatientView;
import com.omvir.hospital.patient.dto.request.UpdatePatientRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.omvir.hospital.patient.service.PatientService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/patients")
public class PatientController {
    private final PatientService service;

    @GetMapping("/{id}")
    public PatientView get(@PathVariable Long id) { return service.get(id); }

    @PutMapping("/{id}")
    public PatientView update(@PathVariable Long id, @Valid @RequestBody UpdatePatientRequest r) { return service.update(id, r); }
}
