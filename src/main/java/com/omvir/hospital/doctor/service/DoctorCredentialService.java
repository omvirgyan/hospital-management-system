package com.omvir.hospital.doctor.service;

import com.omvir.hospital.auth.enums.Role;
import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.doctor.dto.request.*;
import com.omvir.hospital.doctor.dto.response.*;
import com.omvir.hospital.doctor.entity.*;
import com.omvir.hospital.doctor.enums.DoctorStatus;
import com.omvir.hospital.doctor.mapper.DoctorCredentialMapper;
import com.omvir.hospital.doctor.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service @RequiredArgsConstructor
public class DoctorCredentialService {
    private final DoctorProfileRepository doctors;
    private final DoctorEducationRepository education;
    private final DoctorExperienceRepository experience;
    private final DoctorCertificationRepository certifications;
    private final DoctorCredentialMapper mapper;
    private final CurrentUser current;

    @Transactional(readOnly = true)
    public List<EducationView> education(Long doctorId) {
        activeDoctor(doctorId);
        return education.findByDoctorIdOrderByIdDesc(doctorId).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public EducationView addEducation(Long doctorId, EducationRequest request) {
        DoctorProfile doctor = writableDoctor(doctorId);
        DoctorEducation entity = mapper.toEntity(request);
        entity.setDoctor(doctor);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(education.save(entity));
    }

    @Transactional
    public EducationView updateEducation(Long doctorId, Long recordId, EducationRequest request) {
        writableDoctor(doctorId);
        DoctorEducation entity = education.findById(recordId).orElseThrow(() -> notFound("Education"));
        ensureDoctor(doctorId, entity.getDoctor().getId());
        mapper.update(request, entity);
        entity.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(entity);
    }

    @Transactional
    public void deleteEducation(Long doctorId, Long recordId) {
        writableDoctor(doctorId);
        DoctorEducation entity = education.findById(recordId).orElseThrow(() -> notFound("Education"));
        ensureDoctor(doctorId, entity.getDoctor().getId());
        education.delete(entity);
    }

    @Transactional(readOnly = true)
    public List<ExperienceView> experience(Long doctorId) {
        activeDoctor(doctorId);
        return experience.findByDoctorIdOrderByIdDesc(doctorId).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public ExperienceView addExperience(Long doctorId, ExperienceRequest request) {
        validateDates(request.startDate(), request.endDate());
        DoctorProfile doctor = writableDoctor(doctorId);
        DoctorExperience entity = mapper.toEntity(request);
        entity.setDoctor(doctor);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(experience.save(entity));
    }

    @Transactional
    public ExperienceView updateExperience(Long doctorId, Long recordId, ExperienceRequest request) {
        validateDates(request.startDate(), request.endDate());
        writableDoctor(doctorId);
        DoctorExperience entity = experience.findById(recordId).orElseThrow(() -> notFound("Experience"));
        ensureDoctor(doctorId, entity.getDoctor().getId());
        mapper.update(request, entity);
        entity.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(entity);
    }

    @Transactional
    public void deleteExperience(Long doctorId, Long recordId) {
        writableDoctor(doctorId);
        DoctorExperience entity = experience.findById(recordId).orElseThrow(() -> notFound("Experience"));
        ensureDoctor(doctorId, entity.getDoctor().getId());
        experience.delete(entity);
    }

    @Transactional(readOnly = true)
    public List<CertificationView> certifications(Long doctorId) {
        activeDoctor(doctorId);
        return certifications.findByDoctorIdOrderByIdDesc(doctorId).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public CertificationView addCertification(Long doctorId, CertificationRequest request) {
        validateDates(request.issueDate(), request.expiryDate());
        DoctorProfile doctor = writableDoctor(doctorId);
        DoctorCertification entity = mapper.toEntity(request);
        entity.setDoctor(doctor);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(certifications.save(entity));
    }

    @Transactional
    public CertificationView updateCertification(Long doctorId, Long recordId, CertificationRequest request) {
        validateDates(request.issueDate(), request.expiryDate());
        writableDoctor(doctorId);
        DoctorCertification entity = certifications.findById(recordId).orElseThrow(() -> notFound("Certification"));
        ensureDoctor(doctorId, entity.getDoctor().getId());
        mapper.update(request, entity);
        entity.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(entity);
    }

    @Transactional
    public void deleteCertification(Long doctorId, Long recordId) {
        writableDoctor(doctorId);
        DoctorCertification entity = certifications.findById(recordId).orElseThrow(() -> notFound("Certification"));
        ensureDoctor(doctorId, entity.getDoctor().getId());
        certifications.delete(entity);
    }

    private DoctorProfile activeDoctor(Long id) {
        DoctorProfile doctor = doctors.findById(id).orElseThrow(() -> notFound("Doctor"));
        if (doctor.getStatus() != DoctorStatus.ACTIVE) throw notFound("Doctor");
        return doctor;
    }

    private DoctorProfile writableDoctor(Long id) {
        DoctorProfile doctor = doctors.findById(id).orElseThrow(() -> notFound("Doctor"));
        var actor = current.get();
        if (actor.getRole() != Role.HOSPITAL_ADMIN && !doctor.getUser().getId().equals(actor.getId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Not your doctor profile");
        return doctor;
    }

    private void ensureDoctor(Long requestedId, Long actualId) {
        if (!requestedId.equals(actualId)) throw notFound("Doctor credential");
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start != null && end != null && end.isBefore(start))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE", "End date must not precede start date");
    }

    private ApiException notFound(String name) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", name + " not found");
    }
}
