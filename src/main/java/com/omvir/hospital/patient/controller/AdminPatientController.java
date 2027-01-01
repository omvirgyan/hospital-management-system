package com.omvir.hospital.patient.controller;

import com.omvir.hospital.patient.dto.response.PatientDirectoryView;
import com.omvir.hospital.patient.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDate;
import com.omvir.hospital.patient.enums.PatientStatus;

@RestController @RequiredArgsConstructor
public class AdminPatientController {
    private final PatientService service;

    @GetMapping("/api/v1/admin/patients") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public Page<PatientDirectoryView> directory(@RequestParam(defaultValue = "") String search,
                                                @RequestParam(required = false) PatientStatus status,
                                                @RequestParam(required = false) LocalDate from,
                                                @RequestParam(required = false) LocalDate to, Pageable page) {
        return service.directory(search, status, from, to, page);
    }

    @GetMapping("/api/v1/admin/patients/{id}") @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public PatientDirectoryView patient(@PathVariable Long id) { return service.directoryPatient(id); }
}
