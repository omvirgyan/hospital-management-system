package com.omvir.hospital.medicalrecord.entity;
import com.omvir.hospital.patient.entity.PatientProfile;

import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.medicalrecord.enums.PatientConditionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patient_conditions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientCondition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @Column(nullable = false)
    private String conditionName;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDate diagnosedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PatientConditionStatus status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", nullable = false)
    private User recordedBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
