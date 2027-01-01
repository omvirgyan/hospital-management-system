package com.omvir.hospital.appointment.service;
import org.springframework.stereotype.Service;
import com.omvir.hospital.appointment.dto.request.BookRequest;
import com.omvir.hospital.appointment.dto.request.AdminBookRequest;
import com.omvir.hospital.appointment.dto.response.AppointmentView;
import com.omvir.hospital.appointment.repository.AppointmentRepository;

import com.omvir.hospital.appointment.mapper.AppointmentMapper;
import com.omvir.hospital.common.*;
import com.omvir.hospital.doctor.entity.DoctorProfile;
import com.omvir.hospital.doctor.repository.*;
import com.omvir.hospital.appointment.entity.Appointment;
import com.omvir.hospital.patient.entity.PatientProfile;
import com.omvir.hospital.auth.enums.*;
import com.omvir.hospital.doctor.enums.*;
import com.omvir.hospital.appointment.enums.*;
import com.omvir.hospital.patient.repository.PatientRepository;
import com.omvir.hospital.patient.enums.PatientStatus;
import com.omvir.hospital.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.Set;
import java.util.List;

@Service  @RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentMapper mapper;
    private static final Set<AppointmentStatus> ACTIVE = Set.of(AppointmentStatus.BOOKED, AppointmentStatus.CONFIRMED);
    private final AppointmentRepository appointments;
    private final DoctorLockRepository doctorLocks;
    private final DoctorProfileRepository doctors;
    private final DoctorAvailabilityRepository availability;
    private final DoctorLeaveRepository leaves;
    private final PatientRepository patients;
    private final CurrentUser current;
    private final AuditService audit;
    private final Clock clock;


    @PreAuthorize("hasRole('PATIENT')") @Transactional
    public AppointmentView book(BookRequest r) {
        PatientProfile patient = patients.findByUserId(current.get().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Patient profile not found"));
        return create(r, patient);
    }

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional
    public AppointmentView adminBook(AdminBookRequest r) {
        PatientProfile patient = patients.findById(r.patientId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Patient profile not found"));
        if (patient.getStatus() != PatientStatus.ACTIVE)
            throw new ApiException(HttpStatus.CONFLICT, "PATIENT_INACTIVE", "Patient account is inactive");
        AppointmentView created = create(new BookRequest(r.doctorId(), r.date(), r.startTime(), r.reason()), patient);
        audit.record("CREATE_APPOINTMENT:" + created.id(), patient.getId());
        return created;
    }

    private AppointmentView create(BookRequest r, PatientProfile patient) {
        if (r.date().isBefore(LocalDate.now(clock)) || LocalDateTime.of(r.date(), r.startTime()).isBefore(LocalDateTime.now(clock)))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE", "Slot must be in the future");
        DoctorProfile doctor = doctorLocks.lockById(r.doctorId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor not found"));
        if (doctor.getStatus() != DoctorStatus.ACTIVE) throw new ApiException(HttpStatus.CONFLICT, "DOCTOR_UNAVAILABLE", "Doctor unavailable");
        if (leaves.existsByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatus(doctor.getId(), r.date(), r.date(), DoctorLeaveStatus.APPROVED))
            throw new ApiException(HttpStatus.CONFLICT, "DOCTOR_UNAVAILABLE", "Doctor is on leave");
        short day = (short) r.date().getDayOfWeek().getValue();
        LocalTime end = availability.findByDoctorIdAndDayOfWeekAndActiveTrue(doctor.getId(), day).stream()
                .filter(a -> !r.startTime().isBefore(a.getStartTime()))
                .filter(a -> {
                    long offset = Duration.between(a.getStartTime(), r.startTime()).toMinutes();
                    return offset % a.getSlotDurationMinutes() == 0 && !r.startTime().plusMinutes(a.getSlotDurationMinutes()).isAfter(a.getEndTime());
                })
                .map(a -> r.startTime().plusMinutes(a.getSlotDurationMinutes())).findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "DOCTOR_UNAVAILABLE", "Slot is outside availability"));
        if (appointments.hasConflict(doctor.getId(), r.date(), r.startTime(), end, ACTIVE))
            throw new ApiException(HttpStatus.CONFLICT, "SLOT_ALREADY_BOOKED", "Slot already booked");
        Appointment a = mapper.toEntity(r, doctor, patient, end);
        a.setStatus(AppointmentStatus.BOOKED);
        a.setCreatedAt(LocalDateTime.now(clock)); a.setUpdatedAt(LocalDateTime.now(clock));
        try {
            return mapper.toResponse(appointments.saveAndFlush(a));
        } catch (DataIntegrityViolationException ex) {
            if (isDuplicateSlotViolation(ex)) {
                throw new ApiException(HttpStatus.CONFLICT, "SLOT_ALREADY_BOOKED", "Slot already booked");
            }
            throw ex;
        }
    }

    
    @Transactional(readOnly = true)
    public AppointmentView get(Long id) { Appointment a = appointment(id); authorize(a); return mapper.toResponse(a); }

    @Transactional(readOnly = true)
    public Page<AppointmentView> list(Pageable page) {
        var user = current.get();
        if (user.getRole() == Role.PATIENT) return patients.findByUserId(user.getId())
                .map(p -> appointments.findByPatientId(p.getId(), page).map(mapper::toResponse)).orElse(Page.empty(page));
        if (user.getRole() == Role.DOCTOR) return doctors.findByUserId(user.getId())
                .map(d -> appointments.findByDoctorId(d.getId(), page).map(mapper::toResponse)).orElse(Page.empty(page));
        return appointments.findAll(page).map(mapper::toResponse);
    }

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional(readOnly = true)
    public Page<AppointmentView> adminList(String search, AppointmentStatus status, LocalDate from, LocalDate to, Pageable page) {
        return appointments.searchAdmin(search == null || search.isBlank() ? null : search.trim(), status, from, to, page)
                .map(mapper::toResponse);
    }

    @PreAuthorize("hasRole('DOCTOR')") @Transactional(readOnly = true)
    public List<AppointmentView> doctorSchedule(LocalDate from, LocalDate to) {
        if (to.isBefore(from) || to.isAfter(from.plusDays(31)))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_RANGE", "Choose a range of at most 31 days");
        DoctorProfile doctor = doctors.findByUserId(current.get().getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Doctor profile not found"));
        return appointments.findByDoctorIdAndAppointmentDateBetweenOrderByAppointmentDateAscStartTimeAsc(doctor.getId(), from, to)
                .stream().map(mapper::toResponse).toList();
    }

     @Transactional
    public AppointmentView cancel(Long id) {
        Appointment a = lockedAppointment(id);
        var user = current.get();
        if (user.getRole() != Role.HOSPITAL_ADMIN && !a.getPatient().getUser().getId().equals(user.getId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Not your appointment");
        if (!ACTIVE.contains(a.getStatus())) throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Appointment cannot be cancelled");
        if (LocalDateTime.of(a.getAppointmentDate(), a.getStartTime()).isBefore(LocalDateTime.now(clock).plusHours(2)))
            throw new ApiException(HttpStatus.CONFLICT, "TOO_LATE", "Cancel at least two hours before appointment");
        a.setStatus(AppointmentStatus.CANCELLED); a.setUpdatedAt(LocalDateTime.now(clock));
        if (user.getRole() == Role.HOSPITAL_ADMIN) audit.record("CANCEL_APPOINTMENT:" + id, a.getPatient().getId());
        return mapper.toResponse(a);
    }

     @Transactional
    public AppointmentView complete(Long id) { return doctorTransition(id, AppointmentStatus.COMPLETED); }
     @Transactional
    public AppointmentView noShow(Long id) { return doctorTransition(id, AppointmentStatus.NO_SHOW); }

    private AppointmentView doctorTransition(Long id, AppointmentStatus target) {
        Appointment a = lockedAppointment(id);
        var user = current.get();
        if (user.getRole() != Role.HOSPITAL_ADMIN && !a.getDoctor().getUser().getId().equals(user.getId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Not your appointment");
        if (!ACTIVE.contains(a.getStatus())) throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Appointment already closed");
        if (LocalDateTime.of(a.getAppointmentDate(), a.getStartTime()).isAfter(LocalDateTime.now(clock)))
            throw new ApiException(HttpStatus.CONFLICT, "TOO_EARLY", "Appointment has not started");
        a.setStatus(target); a.setUpdatedAt(LocalDateTime.now(clock));
        if (user.getRole() == Role.HOSPITAL_ADMIN) audit.record(target + "_APPOINTMENT:" + id, a.getPatient().getId());
        return mapper.toResponse(a);
    }
    private Appointment appointment(Long id) { return appointments.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Appointment not found")); }
    private Appointment lockedAppointment(Long id) { return appointments.lockById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Appointment not found")); }
    private void authorize(Appointment a) {
        var user = current.get();
        if (user.getRole() == Role.HOSPITAL_ADMIN || a.getPatient().getUser().getId().equals(user.getId()) || a.getDoctor().getUser().getId().equals(user.getId())) return;
        throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Appointment belongs to another user");
    }

    private boolean isDuplicateSlotViolation(Throwable ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException cve) {
                String constraint = cve.getConstraintName();
                if (constraint != null && constraint.toLowerCase().contains(Appointment.ACTIVE_SLOT_CONSTRAINT)) {
                    return true;
                }
            }
            String message = cause.getMessage();
            if (message != null && message.toLowerCase().contains(Appointment.ACTIVE_SLOT_CONSTRAINT)) {
                return true;
            }
        }
        return false;
    }
}
