package com.omvir.hospital.doctor.controller;

import com.omvir.hospital.doctor.dto.request.*;
import com.omvir.hospital.doctor.dto.response.*;
import com.omvir.hospital.doctor.service.DoctorCredentialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/doctors/{doctorId}")
public class DoctorCredentialController {
    private final DoctorCredentialService service;

    @GetMapping("/education")
    public List<EducationView> education(@PathVariable Long doctorId) { return service.education(doctorId); }

    @PostMapping("/education") @ResponseStatus(HttpStatus.CREATED)
    public EducationView addEducation(@PathVariable Long doctorId, @Valid @RequestBody EducationRequest request) {
        return service.addEducation(doctorId, request);
    }

    @PutMapping("/education/{recordId}")
    public EducationView updateEducation(@PathVariable Long doctorId, @PathVariable Long recordId,
                                         @Valid @RequestBody EducationRequest request) {
        return service.updateEducation(doctorId, recordId, request);
    }

    @DeleteMapping("/education/{recordId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEducation(@PathVariable Long doctorId, @PathVariable Long recordId) {
        service.deleteEducation(doctorId, recordId);
    }

    @GetMapping("/experience")
    public List<ExperienceView> experience(@PathVariable Long doctorId) { return service.experience(doctorId); }

    @PostMapping("/experience") @ResponseStatus(HttpStatus.CREATED)
    public ExperienceView addExperience(@PathVariable Long doctorId, @Valid @RequestBody ExperienceRequest request) {
        return service.addExperience(doctorId, request);
    }

    @PutMapping("/experience/{recordId}")
    public ExperienceView updateExperience(@PathVariable Long doctorId, @PathVariable Long recordId,
                                           @Valid @RequestBody ExperienceRequest request) {
        return service.updateExperience(doctorId, recordId, request);
    }

    @DeleteMapping("/experience/{recordId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExperience(@PathVariable Long doctorId, @PathVariable Long recordId) {
        service.deleteExperience(doctorId, recordId);
    }

    @GetMapping("/certifications")
    public List<CertificationView> certifications(@PathVariable Long doctorId) { return service.certifications(doctorId); }

    @PostMapping("/certifications") @ResponseStatus(HttpStatus.CREATED)
    public CertificationView addCertification(@PathVariable Long doctorId, @Valid @RequestBody CertificationRequest request) {
        return service.addCertification(doctorId, request);
    }

    @PutMapping("/certifications/{recordId}")
    public CertificationView updateCertification(@PathVariable Long doctorId, @PathVariable Long recordId,
                                                 @Valid @RequestBody CertificationRequest request) {
        return service.updateCertification(doctorId, recordId, request);
    }

    @DeleteMapping("/certifications/{recordId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCertification(@PathVariable Long doctorId, @PathVariable Long recordId) {
        service.deleteCertification(doctorId, recordId);
    }
}
