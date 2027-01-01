package com.omvir.hospital.test.entity;

import com.omvir.hospital.patient.entity.PatientProfile;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_order_id", nullable = false)
    private TestOrder testOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @Column(columnDefinition = "TEXT")
    private String result;

    private String unit;

    private String referenceRange;

    private LocalDateTime performedAt;

    private LocalDateTime reportedAt;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    private String reportFileUrl;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}