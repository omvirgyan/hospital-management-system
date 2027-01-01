package com.omvir.hospital.doctor.service;

import com.omvir.hospital.doctor.mapper.DoctorMapper;
import org.springframework.stereotype.Service;
import com.omvir.hospital.doctor.dto.request.ApplicationRequest;
import com.omvir.hospital.doctor.dto.response.ApplicationView;
import com.omvir.hospital.doctor.dto.response.DoctorView;
import com.omvir.hospital.doctor.dto.response.DoctorProfileView;
import com.omvir.hospital.doctor.dto.response.AdminDoctorView;
import com.omvir.hospital.doctor.dto.request.AvailabilityRequest;
import com.omvir.hospital.doctor.dto.response.AvailabilityView;
import com.omvir.hospital.doctor.dto.request.LeaveRequest;
import com.omvir.hospital.doctor.dto.response.LeaveView;
import com.omvir.hospital.doctor.dto.request.RejectRequest;
import com.omvir.hospital.doctor.dto.request.UpdateDoctorRequest;
import com.omvir.hospital.doctor.dto.request.DoctorStatusRequest;
import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.audit.service.AuditService;
import com.omvir.hospital.auth.repository.UserRepository;
import com.omvir.hospital.appointment.enums.AppointmentStatus;
import com.omvir.hospital.appointment.repository.AppointmentRepository;
import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.doctor.entity.*;
import com.omvir.hospital.doctor.repository.*;
import com.omvir.hospital.auth.enums.*;
import com.omvir.hospital.doctor.enums.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.List;
import java.util.Set;

@Service @RequiredArgsConstructor
public class DoctorService {
    private final DoctorMapper mapper;
    private final DoctorRepository applications;
    private final DoctorProfileRepository doctors;
    private final DoctorAvailabilityRepository availability;
    private final DoctorLeaveRepository leaves;
    private final DoctorLockRepository doctorLocks;
    private final AppointmentRepository appointments;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final CurrentUser currentUser;
    private final AuditService audit;
    private final Clock clock;


     @Transactional
    public ApplicationView apply(ApplicationRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email) || applications.existsByEmailIgnoreCase(email))
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "Email already used");
        if (applications.existsByLicenseNumberIgnoreCase(request.licenseNumber()) || doctors.existsByLicenseNumberIgnoreCase(request.licenseNumber()))
            throw new ApiException(HttpStatus.CONFLICT, "LICENSE_EXISTS", "License already used");
        DoctorApplication a = mapper.toApplication(request, email, encoder.encode(request.password()));
        a.setStatus(DoctorApplicationStatus.PENDING); a.setCreatedAt(LocalDateTime.now()); a.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(applications.save(a));
    }

     @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public Page<ApplicationView> applications(String search, DoctorApplicationStatus status, LocalDate from, LocalDate to, Pageable page) {
        if (from != null && to != null && to.isBefore(from))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "End date must follow start date");
        return applications.searchForAdmin(search.trim(), status, from == null ? null : from.atStartOfDay(),
                to == null ? null : to.plusDays(1).atStartOfDay(), page).map(mapper::toResponse);
    }

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional(readOnly = true)
    public ApplicationView applicationView(Long id) { return mapper.toResponse(application(id)); }

     @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional
    public DoctorView approve(Long id) {
        DoctorApplication a = application(id);
        if (a.getStatus() != DoctorApplicationStatus.PENDING) throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Application already reviewed");
        if (users.existsByEmail(a.getEmail()) || doctors.existsByLicenseNumberIgnoreCase(a.getLicenseNumber()))
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE", "Email or license already used");
        User user = mapper.toUser(a);
        user.setRole(Role.DOCTOR); user.setStatus(Status.ACTIVE);
        user.setCreatedAt(LocalDateTime.now()); user.setUpdatedAt(LocalDateTime.now()); user = users.save(user);
        DoctorProfile d = mapper.toProfile(a, user);
        d.setStatus(DoctorStatus.ACTIVE);
        d.setCreatedAt(LocalDateTime.now()); d.setUpdatedAt(LocalDateTime.now());
        a.setStatus(DoctorApplicationStatus.APPROVED); a.setReviewedBy(currentUser.get()); a.setReviewedAt(LocalDateTime.now()); a.setUpdatedAt(LocalDateTime.now());
        a.setPasswordHash("APPROVED");
        DoctorView approved = mapper.toResponse(doctors.save(d)); audit.record("APPROVE_DOCTOR_APPLICATION:" + id, null); return approved;
    }

     @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional
    public ApplicationView reject(Long id, RejectRequest request) {
        DoctorApplication a = application(id);
        if (a.getStatus() != DoctorApplicationStatus.PENDING) throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Application already reviewed");
        a.setStatus(DoctorApplicationStatus.REJECTED); mapper.applyRejection(request, a);
        a.setPasswordHash("REJECTED"); a.setReviewedBy(currentUser.get()); a.setReviewedAt(LocalDateTime.now()); a.setUpdatedAt(LocalDateTime.now());
        audit.record("REJECT_DOCTOR_APPLICATION:" + id, null); return mapper.toResponse(a);
    }

    
    public Page<DoctorView> doctors(String specialization, Pageable page) {
        return doctors.findByStatusAndSpecializationContainingIgnoreCase(DoctorStatus.ACTIVE, specialization, page).map(mapper::toResponse);
    }

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional(readOnly = true)
    public Page<AdminDoctorView> adminDoctors(String search, DoctorStatus status, LocalDate from, LocalDate to, Pageable page) {
        if (from != null && to != null && to.isBefore(from))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "End date must follow start date");
        return doctors.searchForAdmin(search.trim(), status, from == null ? null : from.atStartOfDay(),
                to == null ? null : to.plusDays(1).atStartOfDay(), page).map(this::adminView);
    }

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional(readOnly = true)
    public AdminDoctorView adminDoctor(Long id) { return adminView(doctorProfile(id)); }

    private AdminDoctorView adminView(DoctorProfile d) {
        return new AdminDoctorView(d.getId(), d.getFirstName(), d.getLastName(), d.getUser().getEmail(),
                d.getSpecialization(), d.getQualification(), d.getLicenseNumber(), d.getYearsOfExperience(),
                d.getStatus(), d.getUpdatedAt(), d.getUser().getLastLoginAt());
    }

    
    public DoctorView doctor(Long id) {
        DoctorProfile d = doctorProfile(id);
        if (d.getStatus() != DoctorStatus.ACTIVE) throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor not found");
        return mapper.toResponse(d);
    }

    @PreAuthorize("hasRole('DOCTOR')") @Transactional(readOnly = true)
    public DoctorProfileView ownProfile() {
        DoctorProfile doctor = doctors.findByUserId(currentUser.get().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor profile not found"));
        return mapper.toProfileResponse(doctor);
    }

     @Transactional
    public DoctorView update(Long id, UpdateDoctorRequest request) {
        DoctorProfile d = doctorProfile(id);
        User actor = currentUser.get();
        if (actor.getRole() != Role.HOSPITAL_ADMIN && !d.getUser().getId().equals(actor.getId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Not your profile");
        if (request.firstName() != null && request.firstName().isBlank()
                || request.lastName() != null && request.lastName().isBlank()
                || request.specialization() != null && request.specialization().isBlank())
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PROFILE", "Required doctor profile fields cannot be blank");
        mapper.update(request, d);
        d.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(d);
    }

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional
    public DoctorView status(Long id, DoctorStatusRequest request) {
        DoctorProfile d = doctorProfile(id);
        if (request.status() == DoctorStatus.PENDING)
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_STATE", "Cannot return doctor to pending");
        mapper.updateStatus(request, d); d.setUpdatedAt(LocalDateTime.now());
        d.getUser().setStatus(request.status() == DoctorStatus.ACTIVE ? Status.ACTIVE : Status.SUSPENDED);
        d.getUser().setUpdatedAt(LocalDateTime.now());
        audit.record("CHANGE_DOCTOR_STATUS:" + id + ":" + request.status(), null);
        return mapper.toResponse(d);
    }

     @Transactional
    public AvailabilityView addAvailability(Long id, AvailabilityRequest request) {
        DoctorProfile doctor = doctorLocks.lockById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor not found"));
        requireDoctorOrAdmin(doctor);
        if (!request.endTime().isAfter(request.startTime())) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_TIME", "End must follow start");
        boolean overlaps = availability.findByDoctorIdAndDayOfWeekAndActiveTrue(id, request.dayOfWeek()).stream()
                .anyMatch(existing -> existing.getStartTime().isBefore(request.endTime())
                        && existing.getEndTime().isAfter(request.startTime()));
        if (overlaps) throw new ApiException(HttpStatus.CONFLICT, "AVAILABILITY_OVERLAP", "Availability overlaps an existing time range");
        DoctorAvailability a = mapper.toAvailability(request, doctor);
        a.setActive(true); a.setCreatedAt(LocalDateTime.now()); a.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(availability.save(a));
    }

    @Transactional
    public AvailabilityView updateAvailability(Long doctorId, Long availabilityId, AvailabilityRequest request) {
        DoctorProfile doctor = doctorLocks.lockById(doctorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor not found"));
        requireDoctorOrAdmin(doctor);
        DoctorAvailability existing = ownedAvailability(doctorId, availabilityId);
        if (!request.endTime().isAfter(request.startTime()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_TIME", "End must follow start");
        boolean overlaps = availability.findByDoctorIdAndDayOfWeekAndActiveTrue(doctorId, request.dayOfWeek()).stream()
                .filter(other -> !other.getId().equals(availabilityId))
                .anyMatch(other -> other.getStartTime().isBefore(request.endTime())
                        && other.getEndTime().isAfter(request.startTime()));
        if (overlaps) throw new ApiException(HttpStatus.CONFLICT, "AVAILABILITY_OVERLAP", "Availability overlaps an existing time range");
        existing.setDayOfWeek(request.dayOfWeek());
        existing.setStartTime(request.startTime());
        existing.setEndTime(request.endTime());
        existing.setSlotDurationMinutes(request.slotDurationMinutes());
        existing.setUpdatedAt(LocalDateTime.now());
        audit.record("UPDATE_DOCTOR_AVAILABILITY:" + doctorId + ":" + availabilityId, null);
        return mapper.toResponse(existing);
    }

    @Transactional
    public void removeAvailability(Long doctorId, Long availabilityId) {
        DoctorProfile doctor = doctorLocks.lockById(doctorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor not found"));
        requireDoctorOrAdmin(doctor);
        DoctorAvailability existing = ownedAvailability(doctorId, availabilityId);
        existing.setActive(false);
        existing.setUpdatedAt(LocalDateTime.now());
        audit.record("REMOVE_DOCTOR_AVAILABILITY:" + doctorId + ":" + availabilityId, null);
    }

    private DoctorAvailability ownedAvailability(Long doctorId, Long availabilityId) {
        DoctorAvailability existing = availability.findById(availabilityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Availability not found"));
        if (!existing.getDoctor().getId().equals(doctorId) || !existing.getActive())
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Availability not found");
        return existing;
    }
    
    public List<AvailabilityView> availability(Long id) { doctor(id); return availability.findByDoctorId(id).stream().filter(DoctorAvailability::getActive).map(mapper::toResponse).toList(); }

     @Transactional
    public LeaveView leave(Long id, LeaveRequest request) {
        DoctorProfile doctor = doctorProfile(id); requireDoctorOrAdmin(doctor);
        if (request.startDate().isBefore(LocalDate.now(clock)) || request.endDate().isBefore(request.startDate()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE", "Invalid leave dates");
        DoctorLeave l = mapper.toLeave(request, doctor);
        l.setStatus(DoctorLeaveStatus.PENDING); l.setCreatedAt(LocalDateTime.now()); l.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(leaves.save(l));
    }
     @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional
    public LeaveView approveLeave(Long id) {
        DoctorLeave l = leaves.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Leave not found"));
        if (l.getStatus() != DoctorLeaveStatus.PENDING) throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Leave already reviewed");
        doctorLocks.lockById(l.getDoctor().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor not found"));
        if (appointments.hasActiveBookingsDuringLeave(l.getDoctor().getId(), l.getStartDate(), l.getEndDate(),
                Set.of(AppointmentStatus.BOOKED, AppointmentStatus.CONFIRMED)))
            throw new ApiException(HttpStatus.CONFLICT, "APPOINTMENTS_EXIST", "Cancel or reschedule existing appointments before approving leave");
        l.setStatus(DoctorLeaveStatus.APPROVED); l.setUpdatedAt(LocalDateTime.now()); return mapper.toResponse(l);
    }

    private void requireDoctorOrAdmin(DoctorProfile d) {
        User actor = currentUser.get();
        if (actor.getRole() != Role.HOSPITAL_ADMIN && !d.getUser().getId().equals(actor.getId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Not your doctor profile");
    }
    private DoctorApplication application(Long id) { return applications.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Application not found")); }
    private DoctorProfile doctorProfile(Long id) { return doctors.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor not found")); }
}
