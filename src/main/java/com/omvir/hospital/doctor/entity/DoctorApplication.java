package com.omvir.hospital.doctor.entity;

import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.doctor.enums.DoctorApplicationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "doctor_applications", uniqueConstraints = {
        @UniqueConstraint(name = "uk_application_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_application_license", columnNames = "license_number")})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DoctorApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    private String phone;

    @Column(nullable = false)
    private String specialization;

    private String qualification;

    @Column(nullable = false)
    private String licenseNumber;

    private Integer experienceYears;

    private String documentUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoctorApplicationStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    private LocalDateTime reviewedAt;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
