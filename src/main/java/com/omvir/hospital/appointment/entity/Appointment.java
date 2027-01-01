package com.omvir.hospital.appointment.entity;

import com.omvir.hospital.doctor.entity.DoctorProfile;
import com.omvir.hospital.patient.entity.PatientProfile;
import com.omvir.hospital.appointment.enums.AppointmentStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "appointments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = Appointment.ACTIVE_SLOT_CONSTRAINT,
                        columnNames = {"doctor_id", "appointment_date", "start_time", "active_slot"}
                )
        },
        indexes = {
                @Index(name = "idx_appointment_doctor_slot", columnList = "doctor_id,appointment_date,start_time"),
                @Index(name = "idx_appointment_patient_date", columnList = "patient_id,appointment_date")})
@NoArgsConstructor
@Getter
@Setter
public class Appointment {

    public static final String ACTIVE_SLOT_CONSTRAINT = "uk_appointment_active_slot";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @Column(nullable = false)
    private LocalDate appointmentDate;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    // Non-null only for active bookings so MySQL enforces unique active slots while allowing rebooking after cancellation.
    @Setter(AccessLevel.NONE)
    @Column(name = "active_slot")
    private Boolean activeSlot;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public void setStatus(AppointmentStatus status) {
        this.status = status;
        syncActiveSlot();
    }

    @PrePersist
    @PreUpdate
    void syncActiveSlot() {
        this.activeSlot = status != null && status.isActive() ? Boolean.TRUE : null;
    }
}
