package com.omvir.hospital.medicalrecord.controller;

import com.omvir.hospital.medicalrecord.dto.request.ConditionRequest;
import com.omvir.hospital.medicalrecord.dto.response.ConditionView;
import com.omvir.hospital.medicalrecord.dto.request.AllergyRequest;
import com.omvir.hospital.medicalrecord.dto.response.AllergyView;
import com.omvir.hospital.medicalrecord.dto.request.HistoryRequest;
import com.omvir.hospital.medicalrecord.dto.response.HistoryView;
import com.omvir.hospital.medicalrecord.dto.request.VaccinationRequest;
import com.omvir.hospital.medicalrecord.dto.response.VaccinationView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.omvir.hospital.medicalrecord.service.PatientRecordService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/patients/{patientId}")
public class PatientRecordController {
    private final PatientRecordService service;

    @PostMapping("/conditions") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public ConditionView condition(@PathVariable Long patientId, @Valid @RequestBody ConditionRequest r) { return service.condition(patientId, r); }

    @GetMapping("/conditions")
    public List<ConditionView> conditions(@PathVariable Long patientId) { return service.conditions(patientId); }

    @PostMapping("/allergies") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public AllergyView allergy(@PathVariable Long patientId, @Valid @RequestBody AllergyRequest r) { return service.allergy(patientId, r); }

    @GetMapping("/allergies")
    public List<AllergyView> allergies(@PathVariable Long patientId) { return service.allergies(patientId); }

    @PostMapping("/medical-history") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public HistoryView history(@PathVariable Long patientId, @Valid @RequestBody HistoryRequest r) { return service.history(patientId, r); }

    @GetMapping("/medical-history")
    public List<HistoryView> history(@PathVariable Long patientId) { return service.history(patientId); }

    @PostMapping("/vaccinations") @PreAuthorize("hasRole('DOCTOR')") @ResponseStatus(HttpStatus.CREATED)
    public VaccinationView vaccination(@PathVariable Long patientId, @Valid @RequestBody VaccinationRequest r) { return service.vaccination(patientId, r); }

    @GetMapping("/vaccinations")
    public List<VaccinationView> vaccinations(@PathVariable Long patientId) { return service.vaccinations(patientId); }
}
