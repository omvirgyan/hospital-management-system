package com.omvir.hospital.document.controller;

import com.omvir.hospital.document.dto.response.DocumentView;
import com.omvir.hospital.document.enums.DocumentType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import com.omvir.hospital.document.service.MedicalDocumentService;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/patients/{patientId}/documents")
public class MedicalDocumentController {
    private final MedicalDocumentService service;

    @GetMapping
    public List<DocumentView> list(@PathVariable Long patientId) { return service.list(patientId); }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.CREATED)
    public DocumentView upload(@PathVariable Long patientId, @RequestParam DocumentType documentType, @RequestParam(required = false) String description, @RequestPart MultipartFile file) { return service.upload(patientId, documentType, description, file); }

    @GetMapping("/{documentId}/content")
    public ResponseEntity<byte[]> download(@PathVariable Long patientId, @PathVariable Long documentId) { return service.download(patientId, documentId); }
}
