package com.omvir.hospital.document.service;

import com.omvir.hospital.document.config.SupabaseConfig;
import com.omvir.hospital.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final SupabaseConfig supabaseConfig;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public FileStorageServiceImpl(SupabaseConfig supabaseConfig) {
        this.supabaseConfig = supabaseConfig;
    }

    @Override
    public String uploadFile(MultipartFile file, String folder) {

        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "File cannot be empty");
        }

        try {
            String originalFileName = file.getOriginalFilename();

            if (originalFileName == null || originalFileName.isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "Invalid file name");
            }

            if (file.getSize() > 10_000_000 || !java.util.Set.of("application/pdf", "image/jpeg", "image/png").contains(file.getContentType()))
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "Only PDF, JPEG and PNG files up to 10MB are allowed");
            String extension = originalFileName.contains(".") ? originalFileName.substring(originalFileName.lastIndexOf('.')).toLowerCase() : "";
            if (!java.util.Set.of(".pdf", ".jpg", ".jpeg", ".png").contains(extension))
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "Invalid file extension");
            String uniqueFileName = UUID.randomUUID() + extension;

            String storagePath = folder + "/" + uniqueFileName;

            String uploadUrl =
                    supabaseConfig.getUrl()
                            + "/storage/v1/object/"
                            + supabaseConfig.getBucket()
                            + "/"
                            + storagePath;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(uploadUrl))
                    .header(
                            "apikey",
                            supabaseConfig.getSecretKey()
                    )
                    .header("Authorization", "Bearer " + supabaseConfig.getSecretKey())
                    .header(
                            "Content-Type",
                            file.getContentType() != null
                                    ? file.getContentType()
                                    : "application/octet-stream"
                    )
                    .POST(
                            HttpRequest.BodyPublishers.ofByteArray(
                                    file.getBytes()
                            )
                    )
                    .build();

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {

                throw new RuntimeException(
                        "Supabase upload failed: "
                                + response.statusCode()
                                + " - upload rejected"
                );
            }

            return storagePath;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to read file",
                    e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "File upload interrupted",
                    e
            );
        }
    }

    @Override
    public void deleteFile(String storagePath) {

        try {

            String deleteUrl =
                    supabaseConfig.getUrl()
                            + "/storage/v1/object/"
                            + supabaseConfig.getBucket()
                            + "/"
                            + storagePath;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(deleteUrl))
                    .header(
                            "apikey",
                            supabaseConfig.getSecretKey()
                    )
                    .header("Authorization", "Bearer " + supabaseConfig.getSecretKey())
                    .DELETE()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {

                throw new RuntimeException(
                        "Supabase delete failed: "
                                + response.statusCode()
                                + " - delete rejected"
                );
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to delete file",
                    e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "File deletion interrupted",
                    e
            );
        }
    }

    @Override
    public byte[] downloadFile(String storagePath) {
        if (!storagePath.matches("patients/[0-9]+/[0-9a-f-]+\\.(pdf|jpg|jpeg|png)"))
            throw new IllegalArgumentException("Invalid storage path");
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(supabaseConfig.getUrl() + "/storage/v1/object/" + supabaseConfig.getBucket() + "/" + storagePath))
                    .header("apikey", supabaseConfig.getSecretKey())
                    .header("Authorization", "Bearer " + supabaseConfig.getSecretKey())
                    .GET().build();
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200) throw new RuntimeException("File download failed");
            return response.body();
        } catch (IOException e) { throw new RuntimeException("File download failed", e); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new RuntimeException("File download interrupted", e); }
    }
}
