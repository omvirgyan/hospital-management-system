package com.omvir.hospital.document.mapper;

import com.omvir.hospital.document.dto.response.DocumentView;
import com.omvir.hospital.document.entity.MedicalDocument;
import com.omvir.hospital.document.enums.DocumentType;
import com.omvir.hospital.patient.entity.PatientProfile;
import com.omvir.hospital.auth.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DocumentMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "patient", source = "patient")
    @Mapping(target = "uploadedBy", source = "uploadedBy")
    @Mapping(target = "documentType", source = "documentType")
    @Mapping(target = "fileName", source = "fileName")
    @Mapping(target = "fileUrl", source = "fileUrl")
    @Mapping(target = "description", source = "description")
    MedicalDocument toEntity(PatientProfile patient, User uploadedBy, DocumentType documentType, String fileName, String fileUrl, String description);

    DocumentView toResponse(MedicalDocument document);
}
