package com.omvir.hospital.medicalrecord.service;

import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.consultation.entity.Consultation;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class ClinicalLookup {
    private final EntityManager em;
    private final CurrentUser current;
    private final ClinicalAccess access;

    public Consultation doctorConsultation(Long id, String action) {
        Consultation c = find(Consultation.class, id, "Consultation");
        if (!c.getDoctor().getUser().getId().equals(current.get().getId())) throw forbidden();
        access.doctorWrite(c.getPatient().getId(), action);
        return c;
    }

    public <T> T find(Class<T> type, Long id, String name) {
        T item = em.find(type, id);
        if (item == null) throw notFound(name);
        return item;
    }

    public ApiException notFound(String name) { return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", name + " not found"); }
    public ApiException forbidden() { return new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Not the treating doctor"); }
}
