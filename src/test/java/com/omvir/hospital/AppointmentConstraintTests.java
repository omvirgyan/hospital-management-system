package com.omvir.hospital;

import com.omvir.hospital.appointment.dto.request.BookRequest;
import com.omvir.hospital.appointment.entity.Appointment;
import com.omvir.hospital.appointment.enums.AppointmentStatus;
import com.omvir.hospital.appointment.mapper.AppointmentMapper;
import com.omvir.hospital.appointment.repository.AppointmentRepository;
import com.omvir.hospital.appointment.service.AppointmentService;
import com.omvir.hospital.audit.service.AuditService;
import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.auth.enums.Role;
import com.omvir.hospital.auth.enums.Status;
import com.omvir.hospital.auth.repository.UserRepository;
import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.doctor.entity.DoctorAvailability;
import com.omvir.hospital.doctor.entity.DoctorProfile;
import com.omvir.hospital.doctor.enums.DoctorStatus;
import com.omvir.hospital.doctor.repository.DoctorAvailabilityRepository;
import com.omvir.hospital.doctor.repository.DoctorLeaveRepository;
import com.omvir.hospital.doctor.repository.DoctorLockRepository;
import com.omvir.hospital.doctor.repository.DoctorProfileRepository;
import com.omvir.hospital.patient.entity.PatientProfile;
import com.omvir.hospital.patient.enums.PatientStatus;
import com.omvir.hospital.patient.repository.PatientRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
class AppointmentConstraintTests {

    @Autowired AppointmentRepository appointments;
    @Autowired UserRepository users;
    @Autowired DoctorProfileRepository doctors;
    @Autowired PatientRepository patients;

    private DoctorProfile createDoctor(String tag) {
        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setEmail("constraint-doc-" + tag + "@example.test");
        user.setPassword("$2a$10$dummyhashfortestingonly123456789012345678901234567890");
        user.setRole(Role.DOCTOR);
        user.setStatus(Status.ACTIVE);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user = users.saveAndFlush(user);

        DoctorProfile doctor = new DoctorProfile();
        doctor.setUser(user);
        doctor.setFirstName("Doc");
        doctor.setLastName(tag);
        doctor.setSpecialization("General");
        doctor.setLicenseNumber("LIC-CON-" + tag);
        doctor.setStatus(DoctorStatus.ACTIVE);
        doctor.setCreatedAt(now);
        doctor.setUpdatedAt(now);
        return doctors.saveAndFlush(doctor);
    }

    private PatientProfile createPatient(String tag) {
        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setEmail("constraint-pat-" + tag + "@example.test");
        user.setPassword("$2a$10$dummyhashfortestingonly123456789012345678901234567890");
        user.setRole(Role.PATIENT);
        user.setStatus(Status.ACTIVE);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user = users.saveAndFlush(user);

        PatientProfile patient = new PatientProfile();
        patient.setUser(user);
        patient.setPatientNumber("PAT-CON-" + tag);
        patient.setFirstName("Pat");
        patient.setLastName(tag);
        patient.setDateOfBirth(LocalDate.of(1992, 5, 10));
        patient.setStatus(PatientStatus.ACTIVE);
        patient.setCreatedAt(now);
        patient.setUpdatedAt(now);
        return patients.saveAndFlush(patient);
    }

    private Appointment newAppointment(DoctorProfile doctor, PatientProfile patient,
                                       LocalDate date, LocalTime start, AppointmentStatus status) {
        LocalDateTime now = LocalDateTime.now();
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(date);
        appointment.setStartTime(start);
        appointment.setEndTime(start.plusMinutes(30));
        appointment.setStatus(status);
        appointment.setCreatedAt(now);
        appointment.setUpdatedAt(now);
        return appointment;
    }

    @Test
    void uniqueConstraintBlocksDuplicateActiveSlotsDirectlyAtDatabaseLevel() {
        String tag = UUID.randomUUID().toString().substring(0, 8);
        DoctorProfile doctor = createDoctor(tag + "-a");
        DoctorProfile otherDoctor = createDoctor(tag + "-b");
        PatientProfile patientOne = createPatient(tag + "-1");
        PatientProfile patientTwo = createPatient(tag + "-2");
        LocalDate date = LocalDate.now().plusDays(5);
        LocalTime slot = LocalTime.of(10, 0);

        Appointment first = appointments.saveAndFlush(
                newAppointment(doctor, patientOne, date, slot, AppointmentStatus.BOOKED));
        assertThat(first.getActiveSlot()).isTrue();

        // Bypassing AppointmentService locking/checks: DB unique constraint must reject duplicate BOOKED and CONFIRMED slots.
        assertThatThrownBy(() -> appointments.saveAndFlush(
                newAppointment(doctor, patientTwo, date, slot, AppointmentStatus.BOOKED)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(ex -> assertThat(rootMessages(ex).toLowerCase()).contains(Appointment.ACTIVE_SLOT_CONSTRAINT));

        assertThatThrownBy(() -> appointments.saveAndFlush(
                newAppointment(doctor, patientTwo, date, slot, AppointmentStatus.CONFIRMED)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(ex -> assertThat(rootMessages(ex).toLowerCase()).contains(Appointment.ACTIVE_SLOT_CONSTRAINT));

        // Same time with a different doctor and a different time with the same doctor remain allowed.
        Appointment sameTimeOtherDoctor = appointments.saveAndFlush(
                newAppointment(otherDoctor, patientTwo, date, slot, AppointmentStatus.BOOKED));
        assertThat(sameTimeOtherDoctor.getId()).isNotNull();

        Appointment nextSlotSameDoctor = appointments.saveAndFlush(
                newAppointment(doctor, patientTwo, date, slot.plusMinutes(30), AppointmentStatus.BOOKED));
        assertThat(nextSlotSameDoctor.getId()).isNotNull();
    }

    @Test
    void uniqueConstraintAllowsMultipleCancelledBookingsAndRebookingSameSlot() {
        String tag = UUID.randomUUID().toString().substring(0, 8);
        DoctorProfile doctor = createDoctor(tag);
        PatientProfile patient = createPatient(tag);
        LocalDate date = LocalDate.now().plusDays(6);
        LocalTime slot = LocalTime.of(11, 0);

        Appointment first = appointments.saveAndFlush(
                newAppointment(doctor, patient, date, slot, AppointmentStatus.BOOKED));
        first.setStatus(AppointmentStatus.CANCELLED);
        first = appointments.saveAndFlush(first);
        assertThat(first.getActiveSlot()).isNull();

        Appointment second = appointments.saveAndFlush(
                newAppointment(doctor, patient, date, slot, AppointmentStatus.BOOKED));
        second.setStatus(AppointmentStatus.CANCELLED);
        second = appointments.saveAndFlush(second);
        assertThat(second.getActiveSlot()).isNull();

        // Two cancelled appointments already exist for this slot; a third active booking must still succeed.
        Appointment active = appointments.saveAndFlush(
                newAppointment(doctor, patient, date, slot, AppointmentStatus.BOOKED));
        assertThat(active.getActiveSlot()).isTrue();

        // A fourth concurrent active booking for the same slot is rejected by the database constraint.
        assertThatThrownBy(() -> appointments.saveAndFlush(
                newAppointment(doctor, patient, date, slot, AppointmentStatus.BOOKED)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(ex -> assertThat(rootMessages(ex).toLowerCase()).contains(Appointment.ACTIVE_SLOT_CONSTRAINT));

        active.setStatus(AppointmentStatus.COMPLETED);
        active = appointments.saveAndFlush(active);
        assertThat(active.getActiveSlot()).isNull();
    }

    @Test
    void serviceTranslatesActiveSlotConstraintViolationToConflict() {
        AppointmentMapper mapper = mock(AppointmentMapper.class);
        AppointmentRepository appointmentRepo = mock(AppointmentRepository.class);
        DoctorLockRepository lockRepo = mock(DoctorLockRepository.class);
        DoctorProfileRepository doctorRepo = mock(DoctorProfileRepository.class);
        DoctorAvailabilityRepository availabilityRepo = mock(DoctorAvailabilityRepository.class);
        DoctorLeaveRepository leaveRepo = mock(DoctorLeaveRepository.class);
        PatientRepository patientRepo = mock(PatientRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        AuditService auditService = mock(AuditService.class);
        Clock fixedClock = Clock.fixed(Instant.parse("2027-01-01T08:00:00Z"), ZoneOffset.UTC);

        AppointmentService service = new AppointmentService(
                mapper, appointmentRepo, lockRepo, doctorRepo, availabilityRepo, leaveRepo,
                patientRepo, currentUser, auditService, fixedClock);

        User patientUser = new User();
        patientUser.setId(10L);
        PatientProfile patient = new PatientProfile();
        patient.setId(20L);
        patient.setUser(patientUser);
        DoctorProfile doctor = new DoctorProfile();
        doctor.setId(30L);
        doctor.setStatus(DoctorStatus.ACTIVE);
        LocalDate date = LocalDate.of(2027, 1, 5);
        LocalTime start = LocalTime.of(10, 0);
        DoctorAvailability window = new DoctorAvailability();
        window.setDoctor(doctor);
        window.setDayOfWeek((short) date.getDayOfWeek().getValue());
        window.setStartTime(LocalTime.of(9, 0));
        window.setEndTime(LocalTime.of(12, 0));
        window.setSlotDurationMinutes(30);
        window.setActive(true);

        when(currentUser.get()).thenReturn(patientUser);
        when(patientRepo.findByUserId(10L)).thenReturn(Optional.of(patient));
        when(lockRepo.lockById(30L)).thenReturn(Optional.of(doctor));
        when(availabilityRepo.findByDoctorIdAndDayOfWeekAndActiveTrue(30L, (short) date.getDayOfWeek().getValue()))
                .thenReturn(List.of(window));
        when(mapper.toEntity(any(), any(), any(), any())).thenReturn(new Appointment());
        when(appointmentRepo.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException(
                "Duplicate slot",
                new ConstraintViolationException("Duplicate entry", new SQLException("Duplicate"), Appointment.ACTIVE_SLOT_CONSTRAINT)));

        assertThatThrownBy(() -> service.book(new BookRequest(30L, date, start, "Checkup")))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> {
                    ApiException apiEx = (ApiException) ex;
                    assertThat(apiEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(apiEx.getCode()).isEqualTo("SLOT_ALREADY_BOOKED");
                });
    }

    private String rootMessages(Throwable ex) {
        StringBuilder sb = new StringBuilder();
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause.getMessage() != null) {
                sb.append(cause.getMessage()).append('\n');
            }
        }
        return sb.toString();
    }
}
