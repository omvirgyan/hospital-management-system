package com.omvir.hospital.doctor.entity;

import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.doctor.enums.DoctorStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "doctor_profiles")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DoctorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String profilePhotoUrl;

    private LocalDate dateOfBirth;

    private String gender;

    private String phone;

    private String alternatePhone;

    private String emailDisplay;

    private String addressLine;

    private String city;

    private String state;

    private String postalCode;

    @Column(nullable = false)
    private String specialization;

    private String qualification;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    private Integer yearsOfExperience;

    @Column(columnDefinition = "TEXT")
    private String bio;

    private BigDecimal consultationFee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoctorStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}