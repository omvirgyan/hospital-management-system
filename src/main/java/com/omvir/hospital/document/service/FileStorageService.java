package com.omvir.hospital.document.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String uploadFile(MultipartFile file, String folder);

    void deleteFile(String storagePath);
    byte[] downloadFile(String storagePath);
}
