package com.skintrades.api.features.storage.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.util.UUID;

@Service
public class StorageService {

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.key}")
    private String supabaseKey;

    @Value("${supabase.bucket}")
    private String bucketName;

    private final RestClient restClient;

    public StorageService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public String uploadFile(MultipartFile file, String path) {
        try {
            String filename = UUID.randomUUID().toString() + "-" + file.getOriginalFilename();
            String fullPath = path + "/" + filename;

            // Clean up path to avoid double slashes if path is empty
            if (path == null || path.isEmpty()) {
                fullPath = filename;
            }

            String uploadUrl = supabaseUrl + "/storage/v1/object/" + bucketName + "/" + fullPath;

            String contentType = file.getContentType();
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            restClient.post()
                    .uri(uploadUrl)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(file.getBytes())
                    .retrieve()
                    .toBodilessEntity();

            // Construct public URL
            // Format:
            // https://<project_ref>.supabase.co/storage/v1/object/public/<bucket>/<path>
            return supabaseUrl + "/storage/v1/object/public/" + bucketName + "/" + fullPath;

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        } catch (Exception e) {
            throw new RuntimeException("Error uploading to Supabase: " + e.getMessage(), e);
        }
    }
}
