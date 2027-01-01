package com.omvir.hospital.appointment.repository;

import com.omvir.hospital.appointment.entity.Appointment;
import com.omvir.hospital.appointment.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.Optional;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.id = :id")
    Optional<Appointment> lockById(Long id);
    @Query("select count(a) > 0 from Appointment a where a.doctor.id = :doctorId and a.appointmentDate = :date and a.status in :statuses and a.startTime < :endTime and a.endTime > :startTime")
    boolean hasConflict(Long doctorId, LocalDate date, LocalTime startTime, LocalTime endTime, Collection<AppointmentStatus> statuses);
    @Query("select count(a) > 0 from Appointment a where a.doctor.id = :doctorId and a.appointmentDate between :startDate and :endDate and a.status in :statuses")
    boolean hasActiveBookingsDuringLeave(Long doctorId, LocalDate startDate, LocalDate endDate, Collection<AppointmentStatus> statuses);
    Page<Appointment> findByPatientId(Long patientId, Pageable page);
    Page<Appointment> findByDoctorId(Long doctorId, Pageable page);
    List<Appointment> findByDoctorIdAndAppointmentDateBetweenOrderByAppointmentDateAscStartTimeAsc(Long doctorId, LocalDate from, LocalDate to);
    @Query("select a from Appointment a where (:status is null or a.status = :status) " +
            "and (:fromDate is null or a.appointmentDate >= :fromDate) " +
            "and (:toDate is null or a.appointmentDate <= :toDate) " +
            "and (:search is null or lower(concat(a.patient.firstName, ' ', a.patient.lastName)) like lower(concat('%', :search, '%')) " +
            "or lower(concat(a.doctor.firstName, ' ', a.doctor.lastName)) like lower(concat('%', :search, '%')) " +
            "or lower(a.reason) like lower(concat('%', :search, '%')))")
    Page<Appointment> searchAdmin(String search, AppointmentStatus status, LocalDate fromDate, LocalDate toDate, Pageable page);
    boolean existsByPatientIdAndDoctorIdAndStatusIn(Long patientId, Long doctorId, Collection<AppointmentStatus> statuses);
}
