package com.omvir.hospital.consultation.service;

import com.omvir.hospital.consultation.mapper.ConsultationMapper;
import com.omvir.hospital.consultation.dto.request.ConsultationRequest;
import com.omvir.hospital.consultation.dto.response.ConsultationView;
import com.omvir.hospital.medicalrecord.service.ClinicalAccess;
import com.omvir.hospital.appointment.repository.AppointmentRepository;
import com.omvir.hospital.consultation.repository.ConsultationRepository;
import com.omvir.hospital.common.*;
import com.omvir.hospital.appointment.entity.Appointment;
import com.omvir.hospital.consultation.entity.Consultation;
import com.omvir.hospital.appointment.enums.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.Clock;
import com.omvir.hospital.medicalrecord.service.ClinicalLookup;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Transactional
public class ConsultationService {
    private final ConsultationMapper mapper;
    private final ConsultationRepository consultations;
    private final AppointmentRepository appointments;
    private final CurrentUser current;
    private final ClinicalAccess access;
    private final ClinicalLookup lookup;
    private final Clock clock;

    public ConsultationView consultation(ConsultationRequest r) {
        Appointment a = appointments.lockById(r.appointmentId()).orElseThrow(() -> lookup.notFound("Appointment"));
        if (!a.getDoctor().getUser().getId().equals(current.get().getId())) throw lookup.forbidden();
        if (a.getStatus() == AppointmentStatus.CANCELLED || a.getStatus() == AppointmentStatus.NO_SHOW)
            throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Appointment is closed");
        if (consultations.existsByAppointmentId(a.getId()))
            throw new ApiException(HttpStatus.CONFLICT, "CONSULTATION_EXISTS", "Consultation already exists");
        access.doctorWrite(a.getPatient().getId(), "CREATE_CONSULTATION");
        Consultation c = mapper.toEntity(r, a);
        LocalDateTime now = LocalDateTime.now(clock);
        if (!LocalDateTime.of(a.getAppointmentDate(), a.getStartTime()).isAfter(now)) c.setStartedAt(now);
        c.setCreatedAt(now); c.setUpdatedAt(now);
        return mapper.toResponse(consultations.save(c));
    }

    public ConsultationView start(Long id) {
        Consultation c = consultations.findById(id).orElseThrow(() -> lookup.notFound("Consultation"));
        Appointment a = appointments.lockById(c.getAppointment().getId()).orElseThrow(() -> lookup.notFound("Appointment"));
        if (!a.getDoctor().getUser().getId().equals(current.get().getId())) throw lookup.forbidden();
        if (a.getStatus() == AppointmentStatus.CANCELLED || a.getStatus() == AppointmentStatus.NO_SHOW)
            throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Appointment is closed");
        LocalDateTime now = LocalDateTime.now(clock);
        if (LocalDateTime.of(a.getAppointmentDate(), a.getStartTime()).isAfter(now))
            throw new ApiException(HttpStatus.CONFLICT, "TOO_EARLY", "Appointment has not started");
        if (c.getStartedAt() == null) { c.setStartedAt(now); c.setUpdatedAt(now); }
        return mapper.toResponse(c);
    }

    public ConsultationView consultation(Long id) {
        Consultation c = consultations.findById(id).orElseThrow(() -> lookup.notFound("Consultation")); access.read(c.getPatient().getId(), "READ_CONSULTATION"); return mapper.toResponse(c);
    }

}
