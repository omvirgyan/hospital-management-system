package com.omvir.hospital.document.service;

import com.omvir.hospital.document.mapper.DocumentMapper;
import org.springframework.stereotype.Service;
import com.omvir.hospital.document.dto.response.DocumentView;
import com.omvir.hospital.medicalrecord.service.ClinicalAccess;
import com.omvir.hospital.common.*;
import com.omvir.hospital.document.entity.MedicalDocument;
import com.omvir.hospital.document.repository.MedicalDocumentRepository;
import com.omvir.hospital.document.enums.DocumentType;
import com.omvir.hospital.document.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;

@Service  @RequiredArgsConstructor
public class MedicalDocumentService {
    private final DocumentMapper mapper;
    private final MedicalDocumentRepository documents;
    private final FileStorageService storage;
    private final ClinicalAccess access;
    private final CurrentUser current;

     @Transactional
    public DocumentView upload(Long patientId, DocumentType documentType,
                               String description, MultipartFile file) {
        var patient = access.read(patientId, "UPLOAD_DOCUMENT");
        String key = storage.uploadFile(file, "patients/" + patientId);
        MedicalDocument d = mapper.toEntity(patient, current.get(), documentType, file.getOriginalFilename(), key, description);
        d.setUploadedAt(LocalDateTime.now()); d.setCreatedAt(LocalDateTime.now()); d.setUpdatedAt(LocalDateTime.now());
        try { documents.saveAndFlush(d); } catch (RuntimeException e) { storage.deleteFile(key); throw e; }
        return mapper.toResponse(d);
    }

    @Transactional
    public List<DocumentView> list(Long patientId) {
        access.read(patientId, "READ_DOCUMENTS");
        return documents.findByPatientIdOrderByUploadedAtDesc(patientId).stream().map(mapper::toResponse).toList();
    }

     @Transactional
    public ResponseEntity<byte[]> download(Long patientId, Long documentId) {
        access.read(patientId, "DOWNLOAD_DOCUMENT");
        MedicalDocument d = documents.findById(documentId).orElse(null);
        if (d == null || !d.getPatient().getId().equals(patientId))
            throw new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Document not found");
        String name = d.getFileName().replaceAll("[\\r\\n\"]", "_");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM).body(storage.downloadFile(d.getFileUrl()));
    }
}
